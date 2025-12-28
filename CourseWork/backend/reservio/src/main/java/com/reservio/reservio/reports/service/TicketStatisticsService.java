package com.reservio.reservio.reports.service;

import com.reservio.reservio.reports.dto.TicketStatisticsResponse;
import com.reservio.reservio.ticket.model.Ticket;
import com.reservio.reservio.ticket.model.TicketStatus;
import com.reservio.reservio.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketStatisticsService {

    private final TicketRepository ticketRepository;

    public TicketStatisticsResponse getStatistics(LocalDate from, LocalDate to) {
        LocalDateTime fromTime = from.atStartOfDay();
        LocalDateTime toTime = to.plusDays(1).atStartOfDay(); // включительно до конца дня "to"

        log.info("Запрос статистики по билетам с {} по {}", fromTime, toTime);

        List<Ticket> tickets = ticketRepository.findByBookingBookingDateBetween(fromTime, toTime);

        long total = tickets.size();
        long confirmed = tickets.stream().filter(t -> t.getStatus() == TicketStatus.Подтверждён).count();
        long booked = tickets.stream().filter(t -> t.getStatus() == TicketStatus.Забронирован).count();
        long cancelled = tickets.stream().filter(t -> t.getStatus() == TicketStatus.Отменён).count();

        double totalAmount = tickets.stream()
            .mapToDouble(Ticket::getPrice)
            .sum();

        log.info("Найдено {} билетов. Подтверждено: {}, Забронировано: {}, Отменено: {}", total, confirmed, booked, cancelled);

        return new TicketStatisticsResponse(total, confirmed, booked, cancelled, totalAmount);
    }
}