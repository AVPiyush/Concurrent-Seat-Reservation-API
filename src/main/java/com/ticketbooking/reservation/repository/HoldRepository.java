package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.Hold;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HoldRepository extends JpaRepository<Hold, UUID> {
}