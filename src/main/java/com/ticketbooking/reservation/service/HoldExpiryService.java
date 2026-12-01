package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.entity.Hold;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.SeatRepository;
import jakarta.persistence.EntityManager;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HoldExpiryService {

    private final HoldRepository holdRepository;
    private final SeatRepository seatRepository;
    private final EntityManager entityManager;

    public HoldExpiryService(
            HoldRepository holdRepository,
            SeatRepository seatRepository,
            EntityManager entityManager
    ) {
        this.holdRepository = holdRepository;
        this.seatRepository = seatRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public int expireHolds() {
        Instant now = Instant.now();

        List<Hold> expiredHolds =
                holdRepository.findByStatusAndExpiresAtLessThanEqual(
                        "ACTIVE", now);

        int expiredCount = 0;

        for (Hold hold : expiredHolds) {

            seatRepository.findByIdForUpdate(hold.getSeat().getId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Seat referenced by hold was not found"
                    ));

            // Reload current database state after acquiring the seat lock.
            entityManager.refresh(hold);

            if ("ACTIVE".equals(hold.getStatus())
                    && !hold.getExpiresAt().isAfter(now)) {

                hold.setStatus("EXPIRED");
                expiredCount++;
            }
        }

        return expiredCount;
    }
}