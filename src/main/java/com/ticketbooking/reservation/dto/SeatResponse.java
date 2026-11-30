package com.ticketbooking.reservation.dto;

public record SeatResponse(
        Long seatId,
        String seatLabel,
        String section,
        String rowLabel,
        Integer seatNumber,
        String status
) {
}