package com.ticketbooking.reservation.controller;

import com.ticketbooking.reservation.dto.CreateHoldRequest;
import com.ticketbooking.reservation.dto.HoldResponse;
import com.ticketbooking.reservation.service.HoldService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/v1/seats")
public class HoldController {

    private final HoldService holdService;

    public HoldController(HoldService holdService) {
        this.holdService = holdService;
    }

    @PostMapping("/{seatId}/holds")
    @ResponseStatus(HttpStatus.CREATED)
    public HoldResponse createHold(
            @PathVariable Long seatId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreateHoldRequest request
    ) {
        return holdService.createHold(seatId, request, idempotencyKey);
    }
}