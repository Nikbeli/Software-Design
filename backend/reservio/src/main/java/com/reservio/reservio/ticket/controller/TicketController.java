package com.reservio.reservio.ticket.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import com.reservio.reservio.ticket.dto.TicketCreate;
import com.reservio.reservio.ticket.dto.TicketGet;
import com.reservio.reservio.ticket.dto.TicketUpdate;
import com.reservio.reservio.ticket.model.TicketStatus;
import com.reservio.reservio.ticket.service.TicketService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<TicketGet> create(@Valid @RequestBody TicketCreate ticketCreate) {
        TicketGet ticket = ticketService.create(ticketCreate);
        return ResponseEntity.status(HttpStatus.CREATED).body(ticket);
    }

    @GetMapping
    public ResponseEntity<List<TicketGet>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/my")
    public ResponseEntity<PagedModel<TicketGet>> getMyTickets(
        @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) LocalDateTime endDate,
        @PageableDefault(size = 10) Pageable pageable) {
            
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();   
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new AccessDeniedException("Пользователь не аутентифицирован");
        }
        
        String email = auth.getName();
        
        Page<TicketGet> tickets = ticketService.getTicketsByUserEmail(email, TicketStatus.Подтверждён, 
            startDate, endDate, pageable);
            
        return ResponseEntity.ok(new PagedModel<>(tickets));
    }

    @GetMapping("/by-booking/{bookingId}")
    public ResponseEntity<List<TicketGet>> getByBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(ticketService.getByBookingId(bookingId));
    }

    @GetMapping("/by-session/{sessionId}")
    public ResponseEntity<List<TicketGet>> getBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ticketService.getBySessionId(sessionId));
    }

    @GetMapping("/by-session/{sessionId}/reserved")
    public ResponseEntity<List<TicketGet>> getReservedTicketsBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ticketService.getReservedTicketsBySession(sessionId));
    }

    @GetMapping("/by-status")
    public ResponseEntity<List<TicketGet>> getByStatus(@RequestParam TicketStatus status) {
        return ResponseEntity.ok(ticketService.getByStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<TicketGet>> searchByRow(@RequestParam String row,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ticketService.searchByRow(row, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketGet> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketGet> update(@PathVariable Long id, @Valid @RequestBody TicketUpdate ticketUpdate) {
            return ResponseEntity.ok(ticketService.update(id, ticketUpdate));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ticketService.deleteById(id);
    }
}
