package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.entity.Hold;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.SeatRepository;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HoldExpiryService {

    private final HoldRepository holdRepository;
    private final SeatRepository seatRepository;

    public HoldExpiryService(
            HoldRepository holdRepository,
            SeatRepository seatRepository) {
        this.holdRepository = holdRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public int expireHolds() {
        Instant now = Instant.now();

        List<Hold> expiredHolds =
                holdRepository.findByStatusAndExpiresAtLessThanEqual(
                        "ACTIVE", now);

        int expiredCount = 0;

        for (Hold hold : expiredHolds) {
            // Acquire the same seat lock used by hold creation and confirmation.
            seatRepository.findByIdForUpdate(hold.getSeat().getId())
                    .orElse(null);

            // Recheck after acquiring the lock.
            if ("ACTIVE".equals(hold.getStatus())
                    && !hold.getExpiresAt().isAfter(now)) {
                hold.setStatus("EXPIRED");
                holdRepository.save(hold);
                expiredCount++;
            }
        }

        return expiredCount;
    }
}