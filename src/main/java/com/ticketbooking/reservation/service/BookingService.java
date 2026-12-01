
package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.dto.BookingResponse;
import com.ticketbooking.reservation.entity.Booking;
import com.ticketbooking.reservation.repository.BookingRepository;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.SeatRepository;
import jakarta.persistence.EntityManager;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
public class BookingService {

    private final HoldRepository holdRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final EntityManager entityManager;

    public BookingService(
            HoldRepository holdRepository,
            SeatRepository seatRepository,
            BookingRepository bookingRepository,
            EntityManager entityManager
    ) {
        this.holdRepository = holdRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public BookingResponse confirmHold(
            UUID holdId,
            String customerEmail
    ) {

        // 1. Find the hold belonging to this customer.
        var hold = holdRepository
                .findByIdAndCustomerEmail(holdId, customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Hold not found"
                ));

        // 2. Lock the associated seat.
        seatRepository.findByIdForUpdate(hold.getSeat().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found"
                ));

        // 3. Refresh the hold after obtaining the lock.
        entityManager.refresh(hold);

        // 4. Check hold status.
        if (!"ACTIVE".equals(hold.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Hold is not active"
            );
        }

        // 5. Check expiry.
        Instant now = Instant.now();

        if (!hold.getExpiresAt().isAfter(now)) {
            //hold.setStatus("EXPIRED");

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Hold has expired"
            );
        }

        // 6. Prevent duplicate bookings.
        if (bookingRepository.existsByHold_Id(holdId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking already exists for this hold"
            );
        }

        // 7. Create booking.
        Booking booking = new Booking(
            hold,
            hold.getSeat(),
            hold.getCustomerEmail()
        );

        Booking savedBooking = bookingRepository.saveAndFlush(booking);
        entityManager.refresh(savedBooking);

        // 8. Mark hold as confirmed.
        hold.setStatus("CONFIRMED");

        return new BookingResponse(
                savedBooking.getId(),
                hold.getId(),
                hold.getSeat().getId(),
                savedBooking.getStatus(),
                savedBooking.getBookedAt()
        );
    }
}
