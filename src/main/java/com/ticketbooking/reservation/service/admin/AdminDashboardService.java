package com.ticketbooking.reservation.service.admin;

import com.ticketbooking.reservation.dto.admin.AdminDashboardResponse;
import com.ticketbooking.reservation.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AdminDashboardService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final HoldRepository holdRepository;
    private final WaitlistEntryRepository waitlistRepository;

    public AdminDashboardService(
            EventRepository eventRepository,
            SeatRepository seatRepository,
            BookingRepository bookingRepository,
            HoldRepository holdRepository,
            WaitlistEntryRepository waitlistRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.holdRepository = holdRepository;
        this.waitlistRepository = waitlistRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        return new AdminDashboardResponse(
                eventRepository.count(),
                seatRepository.count(),
                seatRepository.countByActiveTrue(),
                bookingRepository.countByStatus("CONFIRMED"),
                holdRepository.countByStatusAndExpiresAtAfter(
                        "ACTIVE", Instant.now()),
                waitlistRepository.countByStatus("WAITING")
        );
    }
}