package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    boolean existsBySeat_IdAndStatus(Long seatId, String status);
    boolean existsByHold_Id(UUID holdId);
    long countByStatus(String status);
    Optional<Booking> findByIdAndCustomerEmail(
    UUID id,
    String customerEmail
);
}