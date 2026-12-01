
package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.Hold;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface HoldRepository extends JpaRepository<Hold, UUID> {

    boolean existsBySeat_IdAndStatusAndExpiresAtAfter(
            Long seatId,
            String status,
            Instant currentTime
    );

    Optional<Hold> findBySeat_IdAndStatus(
            Long seatId,
            String status
    );
    Optional<Hold> findByIdAndCustomerEmail(UUID id, String customerEmail);
    List<Hold> findByStatusAndExpiresAtLessThanEqual(
        String status,
        Instant currentTime
    );
    List<Hold> findAllByOrderByCreatedAtDesc();
    long countByStatusAndExpiresAtAfter(
        String status, Instant currentTime);
}
