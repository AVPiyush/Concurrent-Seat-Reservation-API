package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.dto.SeatResponse;
import com.ticketbooking.reservation.repository.BookingRepository;
import com.ticketbooking.reservation.repository.EventRepository;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.SeatRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class SeatService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final HoldRepository holdRepository;
    private final BookingRepository bookingRepository;

    public SeatService(
            EventRepository eventRepository,
            SeatRepository seatRepository,
            HoldRepository holdRepository,
            BookingRepository bookingRepository
    ) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
        this.holdRepository = holdRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<SeatResponse> getSeatsForEvent(Long eventId) {

        if (!eventRepository.existsById(eventId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Event not found"
            );
        }

        Instant now = Instant.now();

        return seatRepository.findByEvent_IdAndActiveTrue(eventId)
                .stream()
                .map(seat -> {

                    String status;

                    boolean isBooked =
                            bookingRepository.existsBySeat_IdAndStatus(
                                    seat.getId(), "CONFIRMED"
                            );

                    boolean isHeld =
                            holdRepository.existsBySeat_IdAndStatusAndExpiresAtAfter(
                                    seat.getId(), "ACTIVE", now
                            );

                    if (isBooked) {
                        status = "BOOKED";
                    } else if (isHeld) {
                        status = "HELD";
                    } else {
                        status = "AVAILABLE";
                    }

                    return new SeatResponse(
                            seat.getId(),
                            seat.getSeatLabel(),
                            seat.getSection(),
                            seat.getRowLabel(),
                            seat.getSeatNumber(),
                            status
                    );
                })
                .toList();
    }
}