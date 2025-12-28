package com.reservio.reservio.ticket.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.reservio.reservio.booking.model.Booking;
import com.reservio.reservio.booking.repository.BookingRepository;
import com.reservio.reservio.session.model.Session;
import com.reservio.reservio.session.repository.SessionRepository;
import com.reservio.reservio.ticket.dto.TicketCreate;
import com.reservio.reservio.ticket.dto.TicketGet;
import com.reservio.reservio.ticket.dto.TicketUpdate;
import com.reservio.reservio.ticket.exception.TicketNotFoundException;
import com.reservio.reservio.ticket.mapper.TicketMapper;
import com.reservio.reservio.ticket.model.Ticket;
import com.reservio.reservio.ticket.model.TicketStatus;
import com.reservio.reservio.ticket.repository.TicketRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {

    private static final LocalDateTime SAFE_MIN_DATE = LocalDateTime.of(1900, 1, 1, 0, 0);

    private static final LocalDateTime SAFE_MAX_DATE = LocalDateTime.of(2100, 12, 31, 23, 59, 59);

    @Autowired
    private final TicketRepository ticketRepository;

    @Autowired
    private final BookingRepository bookingRepository;

    @Autowired
    private final SessionRepository sessionRepository;

    @Autowired
    private final TicketMapper ticketMapper;

    @Transactional
    public TicketGet create(TicketCreate ticketCreate) {
        validateCreate(ticketCreate);

        Booking booking = bookingRepository.findById(ticketCreate.bookingId())
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with id: " + ticketCreate.bookingId()));

        Session session = sessionRepository.findById(ticketCreate.sessionId())
                .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + ticketCreate.sessionId()));

        List<TicketStatus> occupiedStatuses = List.of(TicketStatus.Забронирован, TicketStatus.Подтверждён);
    
        if (ticketRepository.existsBySessionIdAndSeatsRowAndSeatsNumberAndStatusIn(ticketCreate.sessionId(),
            ticketCreate.seatsRow(), ticketCreate.seatsNumber(), occupiedStatuses)) {
                throw new IllegalStateException("Место " + ticketCreate.seatsRow() 
                + ticketCreate.seatsNumber() + " на сеансе " + ticketCreate.sessionId() + " уже занято");
        }

        Ticket entity = ticketMapper.toEntity(ticketCreate);
        entity.setBooking(booking);
        entity.setSession(session);
        Ticket saved = ticketRepository.save(entity);
        return ticketMapper.toDto(saved);
    }

    @Transactional
    public TicketGet findById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with id: " + id));

        return ticketMapper.toDto(ticket);
    }

    @Transactional
    public List<TicketGet> getAllTickets() {
        return ticketMapper.toDtoList(ticketRepository.findAll());
    }

    @Transactional
    public List<TicketGet> getByBookingId(Long bookingId) {
        return ticketMapper.toDtoList(ticketRepository.findByBookingId(bookingId));
    }

    @Transactional
    public Page<TicketGet> getTicketsByUserEmail(String email, TicketStatus status, LocalDateTime startDate,
        LocalDateTime endDate, Pageable pageable) {

        LocalDateTime start = (startDate != null) ? startDate : SAFE_MIN_DATE;
        LocalDateTime end = (endDate != null) ? endDate : SAFE_MAX_DATE;
            
        return ticketRepository.findByBookingUserEmailAndStatusAndSessionStartTimeBetween(email, status, 
            start, end, pageable).map(ticketMapper::toDto);
    }

    @Transactional
    public List<TicketGet> getBySessionId(Long sessionId) {
        return ticketMapper.toDtoList(ticketRepository.findBySessionId(sessionId));
    }

    @Transactional
    public List<TicketGet> getByStatus(TicketStatus status) {
        return ticketMapper.toDtoList(ticketRepository.findByStatus(status));
    }

    @Transactional
    public Page<TicketGet> searchByRow(String row, Pageable pageable) {
        Page<Ticket> page = ticketRepository.findBySeatsRowContainingIgnoreCase(row, pageable);
        return page.map(ticketMapper::toDto);
    }

    public List<TicketGet> getReservedTicketsBySession(Long sessionId) {
        List<TicketStatus> reservedStatuses = List.of(TicketStatus.Подтверждён);
        return ticketMapper.toDtoList(ticketRepository.findBySessionIdAndStatusIn(sessionId, reservedStatuses));
    }

    @Transactional
    public TicketGet update(Long id, TicketUpdate ticketUpdate) {
        validateUpdate(ticketUpdate);

        Ticket existing = ticketRepository.findById(id)
            .orElseThrow(() -> new TicketNotFoundException("Ticket not found with id: " + id));
            
        Booking booking = bookingRepository.findById(ticketUpdate.bookingId())
            .orElseThrow(() -> new IllegalArgumentException("Booking not found with id: " + ticketUpdate.bookingId()));

        Session session = sessionRepository.findById(ticketUpdate.sessionId())
            .orElseThrow(() -> new IllegalArgumentException("Session not found with id: " + ticketUpdate.sessionId()));

        ticketMapper.updateEntityFromDto(ticketUpdate, existing);
        Ticket updated = ticketRepository.save(existing);
        updated.setBooking(booking);
        updated.setSession(session);
        return ticketMapper.toDto(updated);
    }

    @Transactional
    public void deleteById(long id) {
        if (!ticketRepository.existsById(id)) {
            throw new TicketNotFoundException("Ticket not found with id: " + id);
        }

        ticketRepository.deleteById(id);
    }

    // --- Валидация --- //
    private void validateCreate(TicketCreate ticketCreate) {

        if (ticketCreate.price() < 0)
            throw new IllegalArgumentException("Price cannot be negative");

        if (ticketCreate.status() == null)
            throw new IllegalArgumentException("Status is required");

        if (ticketCreate.seatsRow() == null || ticketCreate.seatsRow().isBlank())
            throw new IllegalArgumentException("Seat row is required");

        if (ticketCreate.seatsNumber() == null || ticketCreate.seatsNumber().isBlank())
            throw new IllegalArgumentException("Seat number is required");

        if (ticketCreate.bookingId() == null)
            throw new IllegalArgumentException("Valid booking is required");

        if (ticketCreate.sessionId() == null)
            throw new IllegalArgumentException("Valid session is required");
    }

    private void validateUpdate(TicketUpdate ticketUpdate) {

        if (ticketUpdate.price() < 0)
            throw new IllegalArgumentException("Price cannot be negative");

        if (ticketUpdate.status() == null)
            throw new IllegalArgumentException("Status is required");

        if (ticketUpdate.seatsRow() == null || ticketUpdate.seatsRow().isBlank())
            throw new IllegalArgumentException("Seat row is required");

        if (ticketUpdate.seatsNumber() == null || ticketUpdate.seatsNumber().isBlank())
            throw new IllegalArgumentException("Seat number is required");

        if (ticketUpdate.bookingId() == null)
            throw new IllegalArgumentException("Valid booking is required");

        if (ticketUpdate.sessionId() == null)
            throw new IllegalArgumentException("Valid session is required");
    }
}
