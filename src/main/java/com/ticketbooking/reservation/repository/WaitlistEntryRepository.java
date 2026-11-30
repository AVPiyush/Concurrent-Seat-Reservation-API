package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WaitlistEntryRepository
        extends JpaRepository<WaitlistEntry, Long> {
}