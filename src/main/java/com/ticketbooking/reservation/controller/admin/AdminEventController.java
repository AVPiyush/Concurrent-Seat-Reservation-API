package com.ticketbooking.reservation.controller.admin;

import com.ticketbooking.reservation.dto.admin.CreateEventRequest;
import com.ticketbooking.reservation.dto.admin.AdminEventResponse;
import com.ticketbooking.reservation.service.admin.AdminEventService;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/events")
public class AdminEventController {

    private final AdminEventService adminEventService;

    public AdminEventController(AdminEventService adminEventService) {
        this.adminEventService = adminEventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminEventResponse createEvent(
            @Valid @RequestBody CreateEventRequest request) {
        return adminEventService.createEvent(request);
    }

    @GetMapping
    public List<AdminEventResponse> getAllEvents() {
        return adminEventService.getAllEvents();
    }

    @GetMapping("/{eventId}")
    public AdminEventResponse getEventById(
            @PathVariable Long eventId) {
        return adminEventService.getEventById(eventId);
    }
}