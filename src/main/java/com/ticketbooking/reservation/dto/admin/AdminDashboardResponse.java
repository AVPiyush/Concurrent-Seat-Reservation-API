package com.ticketbooking.reservation.dto.admin;

public record AdminDashboardResponse(
        long totalEvents,
        long totalSeats,
        long activeSeats,
        long confirmedBookings,
        long activeHolds,
        long waitingEntries
) {}