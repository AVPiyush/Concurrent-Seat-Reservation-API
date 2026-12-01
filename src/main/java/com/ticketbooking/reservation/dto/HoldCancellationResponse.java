package com.ticketbooking.reservation.dto;

import java.time.Instant;
import java.util.UUID;

public record HoldCancellationResponse(
        UUID holdId,
        Long seatId,
        String status,
        Instant cancelledAt
) {}