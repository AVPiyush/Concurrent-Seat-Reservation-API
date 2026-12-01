package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WaitlistEntryRepository
        extends JpaRepository<WaitlistEntry, Long> {
            Optional<WaitlistEntry> findBySeat_IdAndCustomerEmailAndStatus(
            Long seatId,
            String customerEmail,
            String status
            );

            List<WaitlistEntry> findBySeat_IdAndStatusOrderByCreatedAtAsc(
                    Long seatId,
                    String status
            );

            Optional<WaitlistEntry> findByIdAndCustomerEmail(
                    Long id,
                    String customerEmail
            );
            long countByStatus(String status);
}