package com.ticketbooking.reservation.dto.admin;

import jakarta.validation.constraints.NotNull;

public record UpdateSeatStatusRequest(
        @NotNull Boolean active
) {}