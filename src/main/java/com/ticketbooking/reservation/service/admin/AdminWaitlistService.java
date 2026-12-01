package com.ticketbooking.reservation.service.admin;

import com.ticketbooking.reservation.dto.admin.AdminWaitlistResponse;
import com.ticketbooking.reservation.entity.WaitlistEntry;
import com.ticketbooking.reservation.repository.SeatRepository;
import com.ticketbooking.reservation.repository.WaitlistEntryRepository;

import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminWaitlistService {

    private final SeatRepository seatRepository;
    private final WaitlistEntryRepository waitlistRepository;
    private final EntityManager entityManager;

    public AdminWaitlistService(
            SeatRepository seatRepository,
            WaitlistEntryRepository waitlistRepository,
            EntityManager entityManager) {
        this.seatRepository = seatRepository;
        this.waitlistRepository = waitlistRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<AdminWaitlistResponse> getSeatWaitlist(Long seatId) {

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
    public void removeWaitlistEntry(Long entryId) {

        WaitlistEntry entry = waitlistRepository.findById(entryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Waitlist entry not found"));

        Long seatId = entry.getSeat().getId();

        seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Seat not found"));

        entityManager.refresh(entry);

        if (!"WAITING".equals(entry.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Waitlist entry is no longer waiting");
        }

        entry.setStatus("CANCELLED");
    }

    private AdminWaitlistResponse toResponse(WaitlistEntry entry) {
        return new AdminWaitlistResponse(
                entry.getId(),
                entry.getSeat().getId(),
                entry.getSeat().getSeatLabel(),
                entry.getCustomerEmail(),
                entry.getStatus(),
                entry.getCreatedAt()
        );
    }
}