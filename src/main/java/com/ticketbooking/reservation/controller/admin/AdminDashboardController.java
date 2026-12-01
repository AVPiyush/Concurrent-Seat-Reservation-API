package com.ticketbooking.reservation.controller.admin;

import com.ticketbooking.reservation.dto.admin.AdminDashboardResponse;
import com.ticketbooking.reservation.service.admin.AdminDashboardService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    public AdminDashboardController(
            AdminDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public AdminDashboardResponse getDashboard() {
        return dashboardService.getDashboard();
    }
}