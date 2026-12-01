package com.ticketbooking.reservation.dto.admin;

import java.time.Instant;
import java.util.UUID;

public record AdminHoldResponse(
        UUID id,
        Long seatId,
        String seatLabel,
        String eventName,
        String customerEmail,
        String status,
        Instant createdAt,
        Instant expiresAt,
        Instant cancelledAt
) {}