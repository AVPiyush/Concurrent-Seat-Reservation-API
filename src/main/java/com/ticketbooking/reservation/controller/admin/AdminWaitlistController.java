package com.ticketbooking.reservation.controller.admin;

import com.ticketbooking.reservation.dto.admin.AdminWaitlistResponse;
import com.ticketbooking.reservation.service.admin.AdminWaitlistService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminWaitlistController {

    private final AdminWaitlistService adminWaitlistService;

    public AdminWaitlistController(
            AdminWaitlistService adminWaitlistService) {
        this.adminWaitlistService = adminWaitlistService;
    }

    @GetMapping("/seats/{seatId}/waitlist")
    public List<AdminWaitlistResponse> getSeatWaitlist(
            @PathVariable Long seatId) {
        return adminWaitlistService.getSeatWaitlist(seatId);
    }

    @DeleteMapping("/waitlist/{entryId}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void removeWaitlistEntry(@PathVariable Long entryId) {
        adminWaitlistService.removeWaitlistEntry(entryId);
    }
}