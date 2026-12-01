package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.dto.CancelBookingResponse;
import com.ticketbooking.reservation.entity.Booking;
import com.ticketbooking.reservation.repository.BookingRepository;
import com.ticketbooking.reservation.repository.SeatRepository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingCancellationService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;

    public BookingCancellationService(
            BookingRepository bookingRepository,
            SeatRepository seatRepository) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public CancelBookingResponse cancelBooking(
            UUID bookingId,
            String customerEmail) {

        Booking booking = bookingRepository
                .findByIdAndCustomerEmail(bookingId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        Long seatId = booking.getSeat().getId();

        seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Seat not found"));

        // Read the booking again after acquiring the seat lock.
        booking = bookingRepository
                .findByIdAndCustomerEmail(bookingId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found"));

        // Retrying an already completed cancellation returns the same result.
        if ("CANCELLED".equals(booking.getStatus())) {
            return toResponse(booking);
        }

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Booking cannot be cancelled");
        }

        booking.setStatus("CANCELLED");
        booking.setCancelledAt(Instant.now());

        Booking savedBooking = bookingRepository.save(booking);

        return toResponse(savedBooking);
    }

    private CancelBookingResponse toResponse(Booking booking) {
        return new CancelBookingResponse(
                booking.getId(),
                booking.getSeat().getId(),
                booking.getStatus(),
                booking.getCancelledAt()
        );
    }
}