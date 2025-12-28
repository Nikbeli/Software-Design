package com.reservio.reservio.reports.dto;

import java.time.LocalDateTime;

public record TicketReport(Long id, String eventName, String eventLocation, LocalDateTime eventStartTime,
    String row, String seat, double price, String status, String series, String ik, String number) {}