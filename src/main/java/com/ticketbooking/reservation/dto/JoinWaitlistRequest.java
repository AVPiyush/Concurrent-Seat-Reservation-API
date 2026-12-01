package com.ticketbooking.reservation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinWaitlistRequest(
        @NotBlank
        @Email
        @Size(max = 254)
        String customerEmail
) {}