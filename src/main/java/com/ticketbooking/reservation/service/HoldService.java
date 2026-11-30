package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.dto.CreateHoldRequest;
import com.ticketbooking.reservation.dto.HoldResponse;
import com.ticketbooking.reservation.entity.Hold;
import com.ticketbooking.reservation.repository.BookingRepository;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.SeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;

@Service
public class HoldService {

    private final SeatRepository seatRepository;
    private final HoldRepository holdRepository;
    private final BookingRepository bookingRepository;

    public HoldService(
            SeatRepository seatRepository,
            HoldRepository holdRepository,
            BookingRepository bookingRepository
    ) {
        this.seatRepository = seatRepository;
        this.holdRepository = holdRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public HoldResponse createHold(Long seatId, CreateHoldRequest request) {

        // 1. Lock the seat row.
        var seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found"
                ));

        // 2. Check whether the seat is active.
        if (!seat.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat is not active"
            );
        }

        // 3. Check event availability.
        var event = seat.getEvent();

        Instant now = Instant.now();

        if (!"ON_SALE".equals(event.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Event is not currently on sale"
            );
        }

        if (event.getSalesOpenAt() != null
                && now.isBefore(event.getSalesOpenAt())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ticket sales have not opened"
            );
        }

        if (event.getSalesCloseAt() != null
                && !now.isBefore(event.getSalesCloseAt())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ticket sales are closed"
            );
        }

        // 4. Check for an existing confirmed booking.
        boolean alreadyBooked =
                bookingRepository.existsBySeat_IdAndStatus(
                        seatId, "CONFIRMED"
                );

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat is already booked"
            );
        }

        // 5. Check for an existing active hold.
        var existingHold = holdRepository.findBySeat_IdAndStatus(
                seatId, "ACTIVE"
        );

        if (existingHold.isPresent()) {

            Hold hold = existingHold.get();

            if (hold.getExpiresAt().isAfter(now)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Seat is currently held"
                );
            }

            // The previous hold expired.
            hold.setStatus("EXPIRED");
        }

        // 6. Create a new five-minute hold.
        Instant expiresAt = now.plus(Duration.ofMinutes(5));

        Hold newHold = new Hold(
                seat,
                request.customerEmail(),
                expiresAt
        );

        Hold savedHold = holdRepository.save(newHold);

        // 7. Return the response.
        return new HoldResponse(
                savedHold.getId(),
                seat.getId(),
                seat.getSeatLabel(),
                savedHold.getStatus(),
                savedHold.getExpiresAt()
        );
    }
}