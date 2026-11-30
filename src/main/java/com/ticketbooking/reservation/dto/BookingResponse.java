package com.ticketbooking.reservation.dto;

import java.time.Instant;
import java.util.UUID;

public record BookingResponse(
        UUID bookingId,
        UUID holdId,
        Long seatId,
        String status,
        Instant bookedAt
) {
}