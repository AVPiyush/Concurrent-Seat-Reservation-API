package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.dto.WaitlistResponse;
import com.ticketbooking.reservation.entity.Seat;
import com.ticketbooking.reservation.entity.WaitlistEntry;
import com.ticketbooking.reservation.repository.BookingRepository;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.SeatRepository;
import com.ticketbooking.reservation.repository.WaitlistEntryRepository;
import jakarta.persistence.EntityManager;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WaitlistService {

    private final SeatRepository seatRepository;
    private final HoldRepository holdRepository;
    private final BookingRepository bookingRepository;
    private final WaitlistEntryRepository waitlistRepository;
    private final EntityManager entityManager;

    public WaitlistService(
            SeatRepository seatRepository,
            HoldRepository holdRepository,
            BookingRepository bookingRepository,
            WaitlistEntryRepository waitlistRepository,
            EntityManager entityManager
    ) {
        this.seatRepository = seatRepository;
        this.holdRepository = holdRepository;
        this.bookingRepository = bookingRepository;
        this.waitlistRepository = waitlistRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public WaitlistResponse joinWaitlist(Long seatId, String customerEmail) {

        Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Seat not found"));

        if (!seat.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Seat is not active");
        }

        if (!bookingRepository.existsBySeat_IdAndStatus(seatId, "CONFIRMED")
                && !holdRepository.existsBySeat_IdAndStatusAndExpiresAtAfter(
                        seatId, "ACTIVE", Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat is available; create a hold instead");
        }

        var existingEntry = waitlistRepository
                .findBySeat_IdAndCustomerEmailAndStatus(
                        seatId, customerEmail, "WAITING");

        if (existingEntry.isPresent()) {
            return toResponse(existingEntry.get());
        }

        WaitlistEntry entry = new WaitlistEntry(seat, customerEmail);

        WaitlistEntry savedEntry = waitlistRepository.saveAndFlush(entry);

        return toResponse(savedEntry);
    }

    @Transactional(readOnly = true)
    public List<WaitlistResponse> getWaitlist(Long seatId) {

        if (!seatRepository.existsById(seatId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Seat not found");
        }

        return waitlistRepository
                .findBySeat_IdAndStatusOrderByCreatedAtAsc(
                        seatId, "WAITING")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void leaveWaitlist(Long entryId, String customerEmail) {

        WaitlistEntry entry = waitlistRepository
                .findByIdAndCustomerEmail(entryId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Waitlist entry not found"));

        // Lock the seat before changing the waitlist entry.
        seatRepository.findByIdForUpdate(entry.getSeat().getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Seat referenced by waitlist entry was not found"
                ));

        // Ensure we check the latest entry state after acquiring the lock.
        entityManager.refresh(entry);

        if (!"WAITING".equals(entry.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Waitlist entry is no longer active");
        }

        entry.setStatus("CANCELLED");
    }

    private WaitlistResponse toResponse(WaitlistEntry entry) {
        return new WaitlistResponse(
                entry.getId(),
                entry.getSeat().getId(),
                entry.getCustomerEmail(),
                entry.getStatus(),
                entry.getCreatedAt()
        );
    }
}