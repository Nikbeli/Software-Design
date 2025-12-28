package com.reservio.reservio.ticket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record TicketRequest(
    @NotBlank String row,
    @NotBlank String number,
    @PositiveOrZero float price
) {}
