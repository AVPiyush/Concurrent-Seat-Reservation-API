package com.ticketbooking.reservation.dto.admin;

public record AdminSeatResponse(
        Long id,
        String seatLabel,
        String rowLabel,
        Integer seatNumber,
        String category,
        boolean active,
        String status
) {}