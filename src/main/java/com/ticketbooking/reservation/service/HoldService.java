
package com.ticketbooking.reservation.service;

import com.ticketbooking.reservation.dto.CreateHoldRequest;
import com.ticketbooking.reservation.dto.HoldResponse;
import com.ticketbooking.reservation.entity.Hold;
import com.ticketbooking.reservation.repository.BookingRepository;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.IdempotencyRecordRepository;
import com.ticketbooking.reservation.repository.SeatRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class HoldService {

    private static final String OPERATION = "CREATE_HOLD";

    private final SeatRepository seatRepository;
    private final HoldRepository holdRepository;
    private final BookingRepository bookingRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public HoldService(
            SeatRepository seatRepository,
            HoldRepository holdRepository,
            BookingRepository bookingRepository,
            IdempotencyRecordRepository idempotencyRecordRepository
    ) {
        this.seatRepository = seatRepository;
        this.holdRepository = holdRepository;
        this.bookingRepository = bookingRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    @Transactional
    public HoldResponse createHold(
            Long seatId,
            CreateHoldRequest request,
            String idempotencyKey
    ) {

        if (idempotencyKey == null
                || idempotencyKey.isBlank()
                || idempotencyKey.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid Idempotency-Key header is required"
            );
        }

        String email = request.customerEmail();
        String requestHash = generateRequestHash(seatId, email);

        // 1. Try to register this idempotency key.
        int inserted = idempotencyRecordRepository.insertIfAbsent(
                email,
                OPERATION,
                idempotencyKey,
                requestHash
        );

        // 2. If the key already exists, handle the retry.
        if (inserted == 0) {

            var existingRecord = idempotencyRecordRepository
                    .findByCustomerEmailAndOperationAndIdempotencyKey(
                            email,
                            OPERATION,
                            idempotencyKey
                    )
                    .orElseThrow(() -> new IllegalStateException(
                            "Idempotency record was not found"
                    ));

            if (!existingRecord.getRequestHash().equals(requestHash)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key was already used with a different request"
                );
            }

            if (existingRecord.getResourceId() == null) {
                throw new IllegalStateException(
                        "Idempotency record has no associated hold"
                );
            }

            Hold originalHold = holdRepository
                    .findById(existingRecord.getResourceId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Original hold was not found"
                    ));

            return toResponse(originalHold);
        }

        // 3. Lock the seat.
        var seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found"
                ));

        // 4. Check seat availability.
        if (!seat.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat is not active"
            );
        }

        var event = seat.getEvent();
        Instant now = Instant.now();

        if (!"ON_SALE".equals(event.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Event is not currently on sale"
            );
        }

        if (event.getSalesOpenAt() != null
                && now.isBefore(event.getSalesOpenAt())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ticket sales have not opened"
            );
        }

        if (event.getSalesCloseAt() != null
                && !now.isBefore(event.getSalesCloseAt())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ticket sales are closed"
            );
        }

        boolean alreadyBooked =
                bookingRepository.existsBySeat_IdAndStatus(
                        seatId, "CONFIRMED"
                );

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat is already booked"
            );
        }

        // 5. Check for an existing active hold.
        var existingHold = holdRepository.findBySeat_IdAndStatus(
                seatId, "ACTIVE"
        );

        if (existingHold.isPresent()) {

            Hold hold = existingHold.get();

            if (hold.getExpiresAt().isAfter(now)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Seat is currently held"
                );
            }

            // Flush the expiry update before inserting another active hold.
            hold.setStatus("EXPIRED");
            holdRepository.saveAndFlush(hold);
        }

        // 6. Create a new five-minute hold.
        Instant expiresAt = now.plus(Duration.ofMinutes(5));

        Hold newHold = new Hold(
                seat,
                email,
                expiresAt
        );

        Hold savedHold = holdRepository.save(newHold);

        // 7. Link the idempotency record to the created hold.
        var record = idempotencyRecordRepository
                .findByCustomerEmailAndOperationAndIdempotencyKey(
                        email,
                        OPERATION,
                        idempotencyKey
                )
                .orElseThrow(() -> new IllegalStateException(
                        "New idempotency record was not found"
                ));

        record.setResourceId(savedHold.getId());
        record.setResponseStatus((short) 201);

        idempotencyRecordRepository.save(record);

        return toResponse(savedHold);
    }

    private String generateRequestHash(Long seatId, String email) {

        try {
            String requestData = seatId + "|" + email;

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    requestData.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    private HoldResponse toResponse(Hold hold) {
        return new HoldResponse(
                hold.getId(),
                hold.getSeat().getId(),
                hold.getSeat().getSeatLabel(),
                hold.getStatus(),
                hold.getExpiresAt()
        );
    }
}
