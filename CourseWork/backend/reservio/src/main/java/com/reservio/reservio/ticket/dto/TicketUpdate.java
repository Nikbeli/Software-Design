package com.reservio.reservio.ticket.dto;

import com.reservio.reservio.ticket.model.TicketStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TicketUpdate(@NotBlank(message = "Seat row is required")
    String seatsRow,

    @NotBlank(message = "Seat number is required")
    String seatsNumber,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price must be non-negative")
    Float price,

    @NotNull(message = "Status is required")
    TicketStatus status,

    @NotNull(message = "Booking ID is required")
    @Min(1)
    Long bookingId,

    @NotNull(message = "Session ID is required")
    @Min(1)
    Long sessionId) {}