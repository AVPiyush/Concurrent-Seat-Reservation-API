package com.ticketbooking.reservation.dto.admin;

import java.time.Instant;

public record AdminEventResponse(
        Long id,
        String name,
        String venue,
        Instant startsAt,
        Instant salesOpenAt,
        Instant salesCloseAt,
        String status,
        int totalSeats
) {}