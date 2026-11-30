package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    boolean existsBySeat_IdAndStatus(Long seatId, String status);
}