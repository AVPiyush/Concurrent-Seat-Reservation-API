package com.ticketbooking.reservation.controller;

import com.ticketbooking.reservation.dto.HoldCancellationResponse;
import com.ticketbooking.reservation.service.HoldCancellationService;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/holds")
@Validated
public class HoldCancellationController {

    private final HoldCancellationService cancellationService;

    public HoldCancellationController(
            HoldCancellationService cancellationService) {
        this.cancellationService = cancellationService;
    }

    @PostMapping("/{holdId}/cancel")
    public HoldCancellationResponse cancelHold(
            @PathVariable UUID holdId,
            @RequestParam @NotBlank @Email String customerEmail) {

        return cancellationService.cancelHold(holdId, customerEmail);
    }
}