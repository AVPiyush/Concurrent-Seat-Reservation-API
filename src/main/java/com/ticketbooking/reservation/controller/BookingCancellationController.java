package com.ticketbooking.reservation.controller;

import com.ticketbooking.reservation.dto.CancelBookingResponse;
import com.ticketbooking.reservation.service.BookingCancellationService;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@Validated
public class BookingCancellationController {

    private final BookingCancellationService cancellationService;

    public BookingCancellationController(
            BookingCancellationService cancellationService) {
        this.cancellationService = cancellationService;
    }

    @PostMapping("/{bookingId}/cancel")
    public CancelBookingResponse cancelBooking(
            @PathVariable UUID bookingId,
            @RequestParam @NotBlank @Email String customerEmail) {

        return cancellationService.cancelBooking(
                bookingId, customerEmail);
    }
}