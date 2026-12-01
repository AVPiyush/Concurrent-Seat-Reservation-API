package com.ticketbooking.reservation.controller;

import com.ticketbooking.reservation.dto.JoinWaitlistRequest;
import com.ticketbooking.reservation.dto.WaitlistResponse;
import com.ticketbooking.reservation.service.WaitlistService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/seats/{seatId}/waitlist")
@Validated
public class WaitlistController {

    private final WaitlistService waitlistService;

    public WaitlistController(WaitlistService waitlistService) {
        this.waitlistService = waitlistService;
    }

    @PostMapping
    public WaitlistResponse joinWaitlist(
            @PathVariable Long seatId,
            @Valid @RequestBody JoinWaitlistRequest request) {

        return waitlistService.joinWaitlist(
                seatId, request.customerEmail());
    }

    @GetMapping
    public List<WaitlistResponse> getWaitlist(
            @PathVariable Long seatId) {

        return waitlistService.getWaitlist(seatId);
    }

    @DeleteMapping("/{entryId}")
    public void leaveWaitlist(
            @PathVariable Long seatId,
            @PathVariable Long entryId,
            @RequestParam @NotBlank @Email String customerEmail) {

        waitlistService.leaveWaitlist(entryId, customerEmail);
    }
}