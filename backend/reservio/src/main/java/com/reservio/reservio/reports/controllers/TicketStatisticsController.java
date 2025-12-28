package com.reservio.reservio.reports.controllers;

import com.reservio.reservio.reports.dto.TicketStatisticsResponse;
import com.reservio.reservio.reports.service.TicketStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class TicketStatisticsController {

    private final TicketStatisticsService statisticsService;

    @GetMapping("/statistics")
    public ResponseEntity<TicketStatisticsResponse> getStatistics(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        TicketStatisticsResponse response = statisticsService.getStatistics(from, to);
        return ResponseEntity.ok(response);
    }
}