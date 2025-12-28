package com.reservio.reservio.ticket.dto;

import com.reservio.reservio.ticket.model.TicketStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record TicketCreate(
    @NotBlank(message = "Seat row is required")
    String seatsRow,

    @NotBlank(message = "Seat number is required")
    String seatsNumber,

    @NotNull(message = "Price is required")
    @PositiveOrZero
    Float price,

    @NotNull(message = "Status is required")
    TicketStatus status,

    @NotNull(message = "Booking ID is required")
    @Min(value = 1, message = "Booking ID must be a positive number")
    Long bookingId,

    @NotNull(message = "Session ID is required")
    @Min(value = 1, message = "Session ID must be a positive number")
    Long sessionId) {}