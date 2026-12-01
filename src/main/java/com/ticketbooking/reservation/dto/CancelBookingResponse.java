package com.ticketbooking.reservation.dto;

import java.time.Instant;
import java.util.UUID;

public record CancelBookingResponse(
    UUID bookingId,
    Long seatId,
    String status,
    Instant cancelledAt
) {}