package com.reservio.reservio.ticket.dto;

import com.reservio.reservio.ticket.model.TicketStatus;

public record TicketGet(long id, float price, TicketStatus status, String seatsRow, String seatsNumber, Long bookingId, Long sessionId) {}