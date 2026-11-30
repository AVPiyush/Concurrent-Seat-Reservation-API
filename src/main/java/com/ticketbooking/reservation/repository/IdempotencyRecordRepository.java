package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyRecordRepository
        extends JpaRepository<IdempotencyRecord, Long> {
}