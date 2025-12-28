package com.reservio.reservio.ticket.repository;

import com.reservio.reservio.ticket.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket>  {

    List<Ticket> findByBookingId(Long bookingId);

    List<Ticket> findBySessionId(Long sessionId);

    List<Ticket> findByStatus(TicketStatus status);

    // Возвращает только "активные" билеты (занятые)
    List<Ticket> findBySessionIdAndStatusIn(Long sessionId, List<TicketStatus> statuses);

    Page<Ticket> findBySeatsRowContainingIgnoreCase(String row, Pageable pageable);

    boolean existsBySessionIdAndSeatsRowAndSeatsNumberAndStatusIn(Long sessionId, String seatsRow,
        String seatsNumber, List<TicketStatus> statuses);

    Page<Ticket> findByBookingUserEmailAndStatusAndSessionStartTimeBetween(String email, TicketStatus status,
        LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // Фильтрация по дате бронирования (через связь с Booking)
    List<Ticket> findByBookingBookingDateBetween(LocalDateTime start, LocalDateTime end);
} 