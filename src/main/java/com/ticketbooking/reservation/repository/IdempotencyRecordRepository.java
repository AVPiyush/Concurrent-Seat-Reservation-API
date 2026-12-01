package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IdempotencyRecordRepository
        extends JpaRepository<IdempotencyRecord, Long> {

    @Modifying
    @Query(value = """
            INSERT INTO idempotency_records (
                customer_email,
                operation,
                idempotency_key,
                request_hash
            )
            VALUES (
                :email,
                :operation,
                :key,
                :requestHash
            )
            ON CONFLICT (
                customer_email,
                operation,
                idempotency_key
            ) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("email") String email,
            @Param("operation") String operation,
            @Param("key") String key,
            @Param("requestHash") String requestHash
    );

    java.util.Optional<IdempotencyRecord>
    findByCustomerEmailAndOperationAndIdempotencyKey(
            String customerEmail,
            String operation,
            String idempotencyKey
    );
}