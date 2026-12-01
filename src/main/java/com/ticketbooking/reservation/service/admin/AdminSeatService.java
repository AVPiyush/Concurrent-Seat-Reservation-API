package com.ticketbooking.reservation.service.admin;

import com.ticketbooking.reservation.dto.admin.AdminSeatResponse;
import com.ticketbooking.reservation.dto.admin.UpdateSeatStatusRequest;
import com.ticketbooking.reservation.entity.Seat;
import com.ticketbooking.reservation.repository.*;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class AdminSeatService {

    private final SeatRepository seatRepository;
    private final HoldRepository holdRepository;
    private final BookingRepository bookingRepository;
    private final EntityManager entityManager;

    public AdminSeatService(
            SeatRepository seatRepository,
            HoldRepository holdRepository,
            BookingRepository bookingRepository,
            EntityManager entityManager) {
        this.seatRepository = seatRepository;
        this.holdRepository = holdRepository;
        this.bookingRepository = bookingRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<AdminSeatResponse> getEventSeats(Long eventId) {
        return seatRepository.findByEvent_Id(eventId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AdminSeatResponse updateSeatStatus(
            Long seatId, UpdateSeatStatusRequest request) {

        Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Seat not found"));

        entityManager.refresh(seat);

        if (!request.active()) {
            boolean hasBooking =
                    bookingRepository.existsBySeat_IdAndStatus(
                            seatId, "CONFIRMED");

            boolean hasActiveHold =
                    holdRepository.existsBySeat_IdAndStatusAndExpiresAtAfter(
                            seatId, "ACTIVE", Instant.now());

            if (hasBooking || hasActiveHold) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot deactivate a seat with a confirmed booking or active hold");
            }
        }

        seat.setActive(request.active());
        return toResponse(seat);
    }

    private AdminSeatResponse toResponse(Seat seat) {
        boolean booked = bookingRepository.existsBySeat_IdAndStatus(
                seat.getId(), "CONFIRMED");

        boolean held = holdRepository
                .existsBySeat_IdAndStatusAndExpiresAtAfter(
                        seat.getId(), "ACTIVE", Instant.now());

        String status = !seat.isActive() ? "INACTIVE"
                : booked ? "BOOKED"
                : held ? "HELD"
                : "AVAILABLE";

        return new AdminSeatResponse(
                seat.getId(),
                seat.getSeatLabel(),
                seat.getRowLabel(),
                seat.getSeatNumber(),
                seat.getSection(),
                seat.isActive(),
                status
        );
    }
}