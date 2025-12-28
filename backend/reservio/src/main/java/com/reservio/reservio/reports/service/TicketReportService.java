package com.reservio.reservio.reports.service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.reservio.reservio.reports.dto.TicketReport;
import com.reservio.reservio.ticket.model.Ticket;
import com.reservio.reservio.session.model.Session;
import com.reservio.reservio.offering.model.Offering;
import com.reservio.reservio.ticket.repository.TicketRepository;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketReportService {

    private final Configuration freemarkerConfig;
    private final TicketRepository ticketRepository; // ← добавьте репозиторий

    public byte[] generateTicketPdf(Long ticketId) throws IOException, TemplateException {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Билет не найден с id: " + ticketId));

        Session session = ticket.getSession();
        Offering offering = session.getOffering();

        String series = "4578";
        String ik = "IK" + String.format("%03d", ticketId % 1000);

        TicketReport dto = new TicketReport(
            ticket.getId(),
            offering.getTitle(),
            session.getLocation(),
            session.getStartTime(),
            ticket.getSeatsRow(),
            ticket.getSeatsNumber(),
            ticket.getPrice(),
            ticket.getStatus().name(),
            series,
            ik,
            String.valueOf(ticketId)
        );

        log.info("Ticket DTO: {}", dto);

        // 5. Подготавливаем данные для шаблона
        Map<String, Object> data = new HashMap<>();
        data.put("ticket", dto);
        data.put("eventDate", dto.eventStartTime().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        data.put("eventTime", dto.eventStartTime().format(DateTimeFormatter.ofPattern("HH:mm")));

        log.info("Data for template ready");

        // 6. Генерация HTML → PDF
        String html = generateHtml(data, "ticket_report.ftl");
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            toPdf(html, os);
            return os.toByteArray();
        }
    }

    private String generateHtml(Map<String, Object> data, String templateName)
            throws IOException, TemplateException {
        Template template = freemarkerConfig.getTemplate(templateName);
        try (StringWriter writer = new StringWriter()) {
            template.process(data, writer);
            return writer.toString();
        }
    }

    private void toPdf(String html, OutputStream os) throws IOException {
        PdfRendererBuilder builder = new PdfRendererBuilder();
        builder.useFastMode();
        String baseUrl = new File("src/main/resources").toURI().toString();
        builder.withHtmlContent(html, baseUrl);
        builder.useFont(() -> getClass().getResourceAsStream("/fonts/times.ttf"), "TimesNewRoman");
        log.info("Генерация PDF...");
        builder.toStream(os);
        builder.run();
    }
}