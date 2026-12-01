package com.ticketbooking.reservation.dto;

import java.time.Instant;

public record WaitlistResponse(
        Long waitlistEntryId,
        Long seatId,
        String customerEmail,
        String status,
        Instant createdAt
) {}