package com.reservio.reservio.reports.controllers;

import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.reservio.reservio.reports.service.TicketReportService;

import java.io.IOException;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class TicketReportController {

    private final TicketReportService ticketReportService;

    @GetMapping("/tickets/{ticketId}/pdf")
    public ResponseEntity<byte[]> getTicketPdf(@PathVariable Long ticketId) {
        try {
            byte[] pdfBytes = ticketReportService.generateTicketPdf(ticketId);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ticket_" + ticketId + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);

        } catch (IOException | TemplateException e) {
            return ResponseEntity
                    .internalServerError()
                    .body(("Ошибка при генерации PDF: " + e.getMessage()).getBytes());
        }
    }
}