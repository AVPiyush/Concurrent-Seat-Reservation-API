package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.dto.HoldCancellationResponse;
import com.ticketbooking.reservation.entity.Hold;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.SeatRepository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HoldCancellationService {

    private final HoldRepository holdRepository;
    private final SeatRepository seatRepository;

    public HoldCancellationService(
            HoldRepository holdRepository,
            SeatRepository seatRepository) {
        this.holdRepository = holdRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public HoldCancellationResponse cancelHold(
            UUID holdId,
            String customerEmail) {

        Hold hold = holdRepository
                .findByIdAndCustomerEmail(holdId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hold not found"));

        Long seatId = hold.getSeat().getId();

        seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Seat not found"));

        // Re-read after acquiring the seat lock.
        hold = holdRepository
                .findByIdAndCustomerEmail(holdId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hold not found"));

        if (!"ACTIVE".equals(hold.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only active holds can be cancelled");
        }

        if (!hold.getExpiresAt().isAfter(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Hold has already expired");
        }

        hold.setStatus("CANCELLED");
        hold.setCancelledAt(Instant.now());

        Hold savedHold = holdRepository.save(hold);

        return new HoldCancellationResponse(
                savedHold.getId(),
                savedHold.getSeat().getId(),
                savedHold.getStatus(),
                savedHold.getCancelledAt()
        );
    }
}