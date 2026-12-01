package com.ticketbooking.reservation.service.admin;

import com.ticketbooking.reservation.dto.admin.AdminHoldResponse;
import com.ticketbooking.reservation.entity.Hold;
import com.ticketbooking.reservation.repository.HoldRepository;
import com.ticketbooking.reservation.repository.SeatRepository;

import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AdminHoldService {

    private final HoldRepository holdRepository;
    private final SeatRepository seatRepository;
    private final EntityManager entityManager;

    public AdminHoldService(
            HoldRepository holdRepository,
            SeatRepository seatRepository,
            EntityManager entityManager) {
        this.holdRepository = holdRepository;
        this.seatRepository = seatRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<AdminHoldResponse> getAllHolds() {
        return holdRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AdminHoldResponse cancelHold(UUID holdId) {

        Hold hold = holdRepository.findById(holdId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Hold not found"));

        Long seatId = hold.getSeat().getId();

        seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Seat not found"));

        entityManager.refresh(hold);

        if (!"ACTIVE".equals(hold.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Hold is not active");
        }

        if (!hold.getExpiresAt().isAfter(Instant.now())) {
            hold.setStatus("EXPIRED");
        } else {
            hold.setStatus("CANCELLED");
            hold.setCancelledAt(Instant.now());
        }

        return toResponse(hold);
    }

    private AdminHoldResponse toResponse(Hold hold) {
        return new AdminHoldResponse(
                hold.getId(),
                hold.getSeat().getId(),
                hold.getSeat().getSeatLabel(),
                hold.getSeat().getEvent().getName(),
                hold.getCustomerEmail(),
                hold.getStatus(),
                hold.getCreatedAt(),
                hold.getExpiresAt(),
                hold.getCancelledAt()
        );
    }
}