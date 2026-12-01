package com.ticketbooking.reservation.controller.admin;

import com.ticketbooking.reservation.dto.admin.*;
import com.ticketbooking.reservation.service.admin.AdminSeatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminSeatController {

    private final AdminSeatService adminSeatService;

    public AdminSeatController(AdminSeatService adminSeatService) {
        this.adminSeatService = adminSeatService;
    }

    @GetMapping("/events/{eventId}/seats")
    public List<AdminSeatResponse> getEventSeats(
            @PathVariable Long eventId) {
        return adminSeatService.getEventSeats(eventId);
    }

    @PatchMapping("/seats/{seatId}/status")
    public AdminSeatResponse updateSeatStatus(
            @PathVariable Long seatId,
            @Valid @RequestBody UpdateSeatStatusRequest request) {
        return adminSeatService.updateSeatStatus(seatId, request);
    }
}