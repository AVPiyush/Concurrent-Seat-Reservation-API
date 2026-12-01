package com.ticketbooking.reservation.dto.admin;

import java.time.Instant;

public record AdminWaitlistResponse(
        Long id,
        Long seatId,
        String seatLabel,
        String customerEmail,
        String status,
        Instant createdAt
) {}