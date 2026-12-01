package com.ticketbooking.reservation.controller.admin;

import com.ticketbooking.reservation.dto.admin.*;
import com.ticketbooking.reservation.service.admin.AdminBookingService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/bookings")
public class AdminBookingController {

    private final AdminBookingService adminBookingService;

    public AdminBookingController(
            AdminBookingService adminBookingService) {
        this.adminBookingService = adminBookingService;
    }

    @GetMapping
    public List<AdminBookingResponse> getAllBookings() {
        return adminBookingService.getAllBookings();
    }

    @GetMapping("/{bookingId}")
    public AdminBookingResponse getBooking(
            @PathVariable UUID bookingId) {
        return adminBookingService.getBooking(bookingId);
    }

    @PostMapping("/{bookingId}/cancel")
    public AdminBookingResponse cancelBooking(
            @PathVariable UUID bookingId,
            @Valid @RequestBody AdminCancelBookingRequest request) {
        return adminBookingService.cancelBooking(bookingId, request);
    }
}