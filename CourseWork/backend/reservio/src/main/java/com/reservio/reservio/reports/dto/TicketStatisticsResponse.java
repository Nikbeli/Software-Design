package com.reservio.reservio.reports.dto;

public record TicketStatisticsResponse(
    long totalTickets,
    long confirmed,
    long booked,
    long cancelled,
    double totalAmount
) {}