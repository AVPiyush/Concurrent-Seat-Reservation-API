package com.ticketbooking.reservation.service.admin;

import com.ticketbooking.reservation.dto.admin.*;
import com.ticketbooking.reservation.entity.Booking;
import com.ticketbooking.reservation.repository.*;

import jakarta.persistence.EntityManager;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AdminBookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final EntityManager entityManager;

    public AdminBookingService(
            BookingRepository bookingRepository,
            SeatRepository seatRepository,
            EntityManager entityManager) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<AdminBookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminBookingResponse getBooking(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        return toResponse(booking);
    }

    @Transactional
    public AdminBookingResponse cancelBooking(
            UUID bookingId,
            AdminCancelBookingRequest request) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        Long seatId = booking.getSeat().getId();

        seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Seat not found"));

        entityManager.refresh(booking);

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed bookings can be cancelled");
        }

        String adminUsername = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        booking.setStatus("CANCELLED");
        booking.setCancelledAt(Instant.now());
        booking.setCancelledBy(adminUsername);
        booking.setCancellationReason(request.reason().trim());

        return toResponse(booking);
    }

    private AdminBookingResponse toResponse(Booking booking) {
        return new AdminBookingResponse(
                booking.getId(),
                booking.getCustomerEmail(),
                booking.getSeat().getId(),
                booking.getSeat().getSeatLabel(),
                booking.getSeat().getEvent().getName(),
                booking.getStatus(),
                booking.getBookedAt(),
                booking.getCancelledAt(),
                booking.getCancelledBy(),
                booking.getCancellationReason()
        );
    }
}