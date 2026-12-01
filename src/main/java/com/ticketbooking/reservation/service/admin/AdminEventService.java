package com.ticketbooking.reservation.service.admin;

import com.ticketbooking.reservation.dto.admin.CreateEventRequest;
import com.ticketbooking.reservation.dto.admin.AdminEventResponse;
import com.ticketbooking.reservation.entity.Event;
import com.ticketbooking.reservation.entity.Seat;
import com.ticketbooking.reservation.repository.EventRepository;
import com.ticketbooking.reservation.repository.SeatRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AdminEventService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public AdminEventService(
            EventRepository eventRepository,
            SeatRepository seatRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public AdminEventResponse createEvent(CreateEventRequest request) {

        if (request.salesOpenAt() != null
                && request.salesCloseAt() != null
                && !request.salesOpenAt().isBefore(request.salesCloseAt())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sales opening time must be before sales closing time"
            );
        }

        Set<String> rowNames = new HashSet<>();

        for (CreateEventRequest.RowRequest row : request.rows()) {
            String normalizedName = row.rowName().trim().toUpperCase();

            if (!rowNames.add(normalizedName)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate row name: " + row.rowName()
                );
            }
        }

        Event event = new Event(
                request.name().trim(),
                request.venue().trim(),
                request.startsAt(),
                request.salesOpenAt(),
                request.salesCloseAt()
        );

        Event savedEvent = eventRepository.saveAndFlush(event);

        List<Seat> seats = new ArrayList<>();

        for (CreateEventRequest.RowRequest row : request.rows()) {

            String rowName = row.rowName().trim().toUpperCase();
            String category = row.category().trim().toUpperCase();

            for (int number = 1; number <= row.seatCount(); number++) {

                String seatLabel = rowName + number;

                seats.add(new Seat(
                        savedEvent,
                        seatLabel,
                        category,
                        rowName,
                        number
                ));
            }
        }

        seatRepository.saveAll(seats);

        return new AdminEventResponse(
                savedEvent.getId(),
                savedEvent.getName(),
                savedEvent.getVenue(),
                savedEvent.getStartsAt(),
                savedEvent.getSalesOpenAt(),
                savedEvent.getSalesCloseAt(),
                savedEvent.getStatus(),
                seats.size()
        );
    }
    @Transactional(readOnly = true)
    public List<AdminEventResponse> getAllEvents() {

        return eventRepository.findAll()
                .stream()
                .map(event -> new AdminEventResponse(
                        event.getId(),
                        event.getName(),
                        event.getVenue(),
                        event.getStartsAt(),
                        event.getSalesOpenAt(),
                        event.getSalesCloseAt(),
                        event.getStatus(),
                        Math.toIntExact(
                                seatRepository.countByEvent_Id(event.getId())
                        )
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminEventResponse getEventById(Long eventId) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Event not found"
                ));

        return new AdminEventResponse(
                event.getId(),
                event.getName(),
                event.getVenue(),
                event.getStartsAt(),
                event.getSalesOpenAt(),
                event.getSalesCloseAt(),
                event.getStatus(),
                Math.toIntExact(
                        seatRepository.countByEvent_Id(eventId)
                )
        );
    }
}