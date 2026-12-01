package com.ticketbooking.reservation.controller;

import com.ticketbooking.reservation.dto.BookingResponse;
import com.ticketbooking.reservation.service.BookingService;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/holds")
@Validated
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/{holdId}/confirm")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse confirmHold(
            @PathVariable UUID holdId,
            @RequestParam
            @NotBlank
            @Email
            String customerEmail
    ) {
        return bookingService.confirmHold(holdId, customerEmail);
    }
}