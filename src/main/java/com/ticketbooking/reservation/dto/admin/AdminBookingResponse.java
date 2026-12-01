package com.ticketbooking.reservation.dto.admin;

import java.time.Instant;
import java.util.UUID;

public record AdminBookingResponse(
        UUID id,
        String customerEmail,
        Long seatId,
        String seatLabel,
        String eventName,
        String status,
        Instant bookedAt,
        Instant cancelledAt,
        String cancelledBy,
        String cancellationReason
) {}