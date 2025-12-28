package com.reservio.reservio.UnitTests;

import com.reservio.reservio.booking.model.Booking;
import com.reservio.reservio.booking.repository.BookingRepository;
import com.reservio.reservio.session.model.Session;
import com.reservio.reservio.session.repository.SessionRepository;
import com.reservio.reservio.ticket.dto.TicketCreate;
import com.reservio.reservio.ticket.dto.TicketGet;
import com.reservio.reservio.ticket.dto.TicketUpdate;
import com.reservio.reservio.ticket.exception.TicketNotFoundException;
import com.reservio.reservio.ticket.mapper.TicketMapper;
import com.reservio.reservio.ticket.model.Ticket;
import com.reservio.reservio.ticket.model.TicketStatus;
import com.reservio.reservio.ticket.repository.TicketRepository;
import com.reservio.reservio.ticket.service.TicketService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class TicketServiceTest {

    private TicketRepository ticketRepository;
    private BookingRepository bookingRepository;
    private SessionRepository sessionRepository;
    private TicketMapper ticketMapper;
    private TicketService ticketService;

    private Ticket ticket;
    private TicketGet ticketGet;
    private Booking booking;
    private Session session;

    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        bookingRepository = mock(BookingRepository.class);
        sessionRepository = mock(SessionRepository.class);
        ticketMapper = mock(TicketMapper.class);
        ticketService = new TicketService(ticketRepository, bookingRepository, sessionRepository, ticketMapper);

        booking = new Booking();
        booking.setId(1L);

        session = new Session();
        session.setId(2L);

        ticket = new Ticket();
        ticket.setId(100L);
        ticket.setPrice(250.0f);
        ticket.setStatus(TicketStatus.Забронирован);
        ticket.setSeatsRow("A");
        ticket.setSeatsNumber("5");
        ticket.setBooking(booking);
        ticket.setSession(session);

        ticketGet = new TicketGet(100L, 250.0f, TicketStatus.Забронирован, "A", "5", 1L, 2L);
    }

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        void shouldCreateTicketSuccessfully() {
            TicketCreate dto = new TicketCreate("A", "5", 250.0f, TicketStatus.Забронирован, 1L, 2L);

            // Мокаем findById, а не existsById!
            when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
            when(sessionRepository.findById(2L)).thenReturn(Optional.of(session));
            when(ticketMapper.toEntity(any(TicketCreate.class))).thenReturn(ticket);
            when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);
            when(ticketMapper.toDto(any(Ticket.class))).thenReturn(ticketGet);

            TicketGet result = ticketService.create(dto);

            assertThat(result).isEqualTo(ticketGet);
            verify(bookingRepository).findById(1L); // verify тоже через findById
            verify(sessionRepository).findById(2L);
            verify(ticketRepository).save(any(Ticket.class));
        }

        @Test
        void shouldThrowWhenBookingNotFound() {
            TicketCreate dto = new TicketCreate("A", "5", 250.0f, TicketStatus.Забронирован, 1L, 2L);
            when(bookingRepository.existsById(1L)).thenReturn(false);

            assertThatThrownBy(() -> ticketService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Booking not found with id: 1");
        }

        @Test
        void shouldThrowWhenSessionNotFound() {
            TicketCreate dto = new TicketCreate("A", "5", 250.0f, TicketStatus.Забронирован, 1L, 2L);

            when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
            when(sessionRepository.findById(2L)).thenReturn(Optional.empty()); // ← вот так!

            assertThatThrownBy(() -> ticketService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Session not found with id: 2");
        }

        @Test
        void shouldThrowOnNegativePrice() {
            TicketCreate dto = new TicketCreate("A", "5", -250.0f, TicketStatus.Забронирован, 1L, 2L); // ❌
                                                                                                       // отрицательная
                                                                                                       // цена

            when(bookingRepository.existsById(1L)).thenReturn(true);
            when(sessionRepository.existsById(2L)).thenReturn(true);

            assertThatThrownBy(() -> ticketService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Price cannot be negative");
        }

        @Test
        void shouldThrowOnNullStatus() {
            TicketCreate dto = new TicketCreate("A", "5", 250.0f, null, 1L, 2L); // ❌ статус null

            when(bookingRepository.existsById(1L)).thenReturn(true);
            when(sessionRepository.existsById(2L)).thenReturn(true);

            assertThatThrownBy(() -> ticketService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Status is required");
        }

        @Test
        void shouldThrowOnBlankSeatRow() {
            TicketCreate dto = new TicketCreate("", "5", 250.0f, TicketStatus.Забронирован, 1L, 2L); // ❌ пустая строка

            when(bookingRepository.existsById(1L)).thenReturn(true);
            when(sessionRepository.existsById(2L)).thenReturn(true);

            assertThatThrownBy(() -> ticketService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Seat row is required");
        }

        @Test
        void shouldThrowOnBlankSeatNumber() {
            TicketCreate dto = new TicketCreate("A", "", 250.0f, TicketStatus.Забронирован, 1L, 2L); // ❌ пустой номер

            when(bookingRepository.existsById(1L)).thenReturn(true);
            when(sessionRepository.existsById(2L)).thenReturn(true);

            assertThatThrownBy(() -> ticketService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Seat number is required");
        }
    }

    @Nested
    @DisplayName("findById")
    class FindByIdTests {

        @Test
        void shouldReturnTicketById() {
            when(ticketRepository.findById(100L)).thenReturn(Optional.of(ticket));
            when(ticketMapper.toDto(any(Ticket.class))).thenReturn(ticketGet);

            TicketGet result = ticketService.findById(100L);

            assertThat(result).isEqualTo(ticketGet);
        }

        @Test
        void shouldThrowWhenTicketNotFound() {
            when(ticketRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> ticketService.findById(999L))
                    .isInstanceOf(TicketNotFoundException.class)
                    .hasMessage("Ticket not found with id: 999");
        }
    }

    @Nested
    @DisplayName("getAllTickets")
    class GetAllTicketsTests {

        @Test
        void shouldReturnAllTickets() {
            when(ticketRepository.findAll()).thenReturn(List.of(ticket));
            when(ticketMapper.toDtoList(anyList())).thenReturn(List.of(ticketGet));

            List<TicketGet> result = ticketService.getAllTickets();

            assertThat(result).containsExactly(ticketGet);
        }
    }

    @Nested
    @DisplayName("getByBookingId")
    class GetByBookingIdTests {

        @Test
        void shouldReturnTicketsByBookingId() {
            when(ticketRepository.findByBookingId(1L)).thenReturn(List.of(ticket));
            when(ticketMapper.toDtoList(anyList())).thenReturn(List.of(ticketGet));

            List<TicketGet> result = ticketService.getByBookingId(1L);

            assertThat(result).containsExactly(ticketGet);
        }
    }

    @Nested
    @DisplayName("getBySessionId")
    class GetBySessionIdTests {

        @Test
        void shouldReturnTicketsBySessionId() {
            when(ticketRepository.findBySessionId(2L)).thenReturn(List.of(ticket));
            when(ticketMapper.toDtoList(anyList())).thenReturn(List.of(ticketGet));

            List<TicketGet> result = ticketService.getBySessionId(2L);

            assertThat(result).containsExactly(ticketGet);
        }
    }

    @Nested
    @DisplayName("getByStatus")
    class GetByStatusTests {

        @Test
        void shouldReturnTicketsByStatus() {
            when(ticketRepository.findByStatus(TicketStatus.Забронирован)).thenReturn(List.of(ticket));
            when(ticketMapper.toDtoList(anyList())).thenReturn(List.of(ticketGet));

            List<TicketGet> result = ticketService.getByStatus(TicketStatus.Забронирован);

            assertThat(result).containsExactly(ticketGet);
        }
    }

    @Nested
    @DisplayName("searchByRow")
    class SearchByRowTests {

        @Test
        void shouldSearchTicketsByRow() {
            Pageable pageable = mock(Pageable.class);
            Page<Ticket> page = new PageImpl<>(List.of(ticket));
            when(ticketRepository.findBySeatsRowContainingIgnoreCase("A", pageable)).thenReturn(page);
            when(ticketMapper.toDto(any(Ticket.class))).thenReturn(ticketGet);

            Page<TicketGet> result = ticketService.searchByRow("A", pageable);

            assertThat(result.getContent()).containsExactly(ticketGet);
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {

        @Test
        void shouldUpdateTicketSuccessfully() {
            TicketUpdate dto = new TicketUpdate("A", "5", 250.0f, TicketStatus.Забронирован, 1L, 2L);

            when(ticketRepository.findById(100L)).thenReturn(Optional.of(ticket));
            when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking)); // ← findById!
            when(sessionRepository.findById(2L)).thenReturn(Optional.of(session)); // ← findById!
            when(ticketMapper.toDto(any(Ticket.class))).thenReturn(ticketGet);
            when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

            TicketGet result = ticketService.update(100L, dto);

            assertThat(result).isNotNull();
            verify(ticketMapper).updateEntityFromDto(dto, ticket);
            verify(ticketRepository).save(ticket);
        }

        @Test
        void shouldThrowWhenUpdatingNonExistentTicket() {
            TicketUpdate dto = new TicketUpdate("A", "5", 250.0f, TicketStatus.Забронирован, 1L, 2L);
            when(ticketRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> ticketService.update(999L, dto))
                    .isInstanceOf(TicketNotFoundException.class)
                    .hasMessage("Ticket not found with id: 999");
        }

        @Test
        void shouldThrowWhenUpdatedBookingNotFound() {
            TicketUpdate dto = new TicketUpdate("A", "5", 250.0f, TicketStatus.Забронирован, 1L, 2L);
            when(ticketRepository.findById(100L)).thenReturn(Optional.of(ticket));
            when(bookingRepository.existsById(1L)).thenReturn(false);

            assertThatThrownBy(() -> ticketService.update(100L, dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Booking not found with id: 1");
        }
    }

    @Nested
    @DisplayName("deleteById")
    class DeleteTests {

        @Test
        void shouldDeleteExistingTicket() {
            when(ticketRepository.existsById(100L)).thenReturn(true);

            ticketService.deleteById(100L);

            verify(ticketRepository).deleteById(100L);
        }

        @Test
        void shouldThrowWhenDeletingNonExistentTicket() {
            when(ticketRepository.existsById(999L)).thenReturn(false);

            assertThatThrownBy(() -> ticketService.deleteById(999L))
                    .isInstanceOf(TicketNotFoundException.class)
                    .hasMessage("Ticket not found with id: 999");
        }
    }
}
