package com.ticketbooking.reservation.controller.admin;

import com.ticketbooking.reservation.dto.admin.AdminHoldResponse;
import com.ticketbooking.reservation.service.admin.AdminHoldService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/holds")
public class AdminHoldController {

    private final AdminHoldService adminHoldService;

    public AdminHoldController(AdminHoldService adminHoldService) {
        this.adminHoldService = adminHoldService;
    }

    @GetMapping
    public List<AdminHoldResponse> getAllHolds() {
        return adminHoldService.getAllHolds();
    }

    @PostMapping("/{holdId}/cancel")
    public AdminHoldResponse cancelHold(@PathVariable UUID holdId) {
        return adminHoldService.cancelHold(holdId);
    }
}