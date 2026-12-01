package com.ticketbooking.reservation.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminCancelBookingRequest(
        @NotBlank
        @Size(max = 500)
        String reason
) {}