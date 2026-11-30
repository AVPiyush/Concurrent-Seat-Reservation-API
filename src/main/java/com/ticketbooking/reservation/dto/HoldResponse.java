package com.ticketbooking.reservation.dto;

import java.time.Instant;
import java.util.UUID;

public record HoldResponse(
        UUID holdId,
        Long seatId,
        String seatLabel,
        String status,
        Instant expiresAt
) {
}