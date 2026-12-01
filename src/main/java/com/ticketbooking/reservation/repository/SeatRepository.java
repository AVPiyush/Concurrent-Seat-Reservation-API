package com.ticketbooking.reservation.repository;

import com.ticketbooking.reservation.entity.Seat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :seatId")
    Optional<Seat> findByIdForUpdate(@Param("seatId") Long seatId);
    List<Seat> findByEvent_IdAndActiveTrue(Long eventId);
    long countByEvent_Id(Long eventId);
    List<Seat> findByEvent_Id(Long eventId);
    long countByActiveTrue();
}