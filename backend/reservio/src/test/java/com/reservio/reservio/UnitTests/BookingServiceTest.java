package com.reservio.reservio.UnitTests;

import com.reservio.reservio.booking.dto.BookingRequest;
import com.reservio.reservio.booking.dto.BookingGet;
import com.reservio.reservio.booking.dto.BookingUpdate;
import com.reservio.reservio.booking.exception.BookingNotFoundException;
import com.reservio.reservio.booking.mapper.BookingMapper;
import com.reservio.reservio.booking.model.Booking;
import com.reservio.reservio.booking.model.PaymentMethod;
import com.reservio.reservio.booking.model.PaymentStatus;
import com.reservio.reservio.booking.repository.BookingRepository;
import com.reservio.reservio.booking.service.BookingService;
import com.reservio.reservio.ticket.repository.TicketRepository;
import com.reservio.reservio.users.entity.User;
import com.reservio.reservio.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BookingServiceTest {

    private BookingRepository bookingRepository;
    private UserRepository userRepository;
    private TicketRepository ticketRepository;
    private BookingMapper bookingMapper;
    private BookingService bookingService;

    private Booking booking;
    private BookingGet bookingGet;
    private User user;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(BookingRepository.class);
        userRepository = mock(UserRepository.class);
        bookingMapper = mock(BookingMapper.class);
        ticketRepository = mock(TicketRepository.class);
        bookingService = new BookingService(bookingRepository, userRepository, bookingMapper, ticketRepository);

        user = new User();
        user.setId(1L);

        booking = new Booking();
        booking.setId(100L);
        booking.setBookingDate(LocalDateTime.of(2025, 6, 1, 15, 0));
        booking.setTotalAmount(500.0f);
        booking.setPaymentStatus(PaymentStatus.Оплачено);
        booking.setPaymentMethod(PaymentMethod.Карта);
        booking.setUser(user);

        bookingGet = new BookingGet(100L, LocalDateTime.of(2025, 6, 1, 15, 0), 500.0f,
                PaymentStatus.Оплачено, PaymentMethod.Карта, user);
    }

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        void shouldCreateBookingSuccessfully() {
            BookingRequest dto = new BookingRequest(
                LocalDateTime.of(2025, 6, 1, 15, 0),
                500.0f,
                PaymentStatus.Оплачено,
                PaymentMethod.Карта,
                user
            );

            when(userRepository.existsById(1L)).thenReturn(true);
            when(bookingMapper.toEntityRequest(dto)).thenReturn(booking);
            when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
            when(bookingMapper.toDto(any(Booking.class))).thenReturn(bookingGet);

            BookingGet result = bookingService.createRequest(dto);

            assertThat(result).isEqualTo(bookingGet);
            verify(userRepository).existsById(1L);
            verify(bookingRepository).save(any(Booking.class));
        }

        @Test
        void shouldThrowWhenUserNotFound() {
            BookingRequest dto = new BookingRequest(
                LocalDateTime.now(),
                100.0f,
                PaymentStatus.Обработка,
                PaymentMethod.Наличные,
                user
            );
            when(userRepository.existsById(1L)).thenReturn(false);

            assertThatThrownBy(() -> bookingService.createRequest(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found with id: 1");
        }

        @Test
        void shouldThrowOnNullBookingDate() {
            BookingRequest dto = new BookingRequest(
                null,
                100.0f,
                PaymentStatus.Обработка,
                PaymentMethod.Карта,
                user
            );
            when(userRepository.existsById(1L)).thenReturn(true);

            assertThatThrownBy(() -> bookingService.createRequest(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Date is required");
        }

        @Test
        void shouldThrowOnNegativeTotalAmount() {
            BookingRequest dto = new BookingRequest(
                LocalDateTime.now(),
                -10.0f,
                PaymentStatus.Обработка,
                PaymentMethod.Карта,
                user
            );
            when(userRepository.existsById(1L)).thenReturn(true);

            assertThatThrownBy(() -> bookingService.createRequest(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Total amount cannot be negative");
        }

        @Test
        void shouldThrowOnNullPaymentStatus() {
            BookingRequest dto = new BookingRequest(
                LocalDateTime.now(),
                100.0f,
                null,
                PaymentMethod.Карта,
                user
            );
            when(userRepository.existsById(1L)).thenReturn(true);

            assertThatThrownBy(() -> bookingService.createRequest(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Payment status is required");
        }

        @Test
        void shouldThrowOnNullPaymentMethod() {
            BookingRequest dto = new BookingRequest(
                LocalDateTime.now(),
                100.0f,
                PaymentStatus.Оплачено,
                null,
                user
            );
            when(userRepository.existsById(1L)).thenReturn(true);

            assertThatThrownBy(() -> bookingService.createRequest(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Payment method is required");
        }

        @Test
        void shouldThrowOnNullUser() {
            BookingRequest dto = new BookingRequest(
                LocalDateTime.now(),
                100.0f,
                PaymentStatus.Оплачено,
                PaymentMethod.Карта,
                null
            );

            assertThatThrownBy(() -> bookingService.createRequest(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User is required");
        }
    }

    // --- остальные тесты: почти без изменений ---

    @Nested
    @DisplayName("findById")
    class FindByIdTests {

        @Test
        void shouldReturnBookingById() {
            when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
            when(bookingMapper.toDto(any(Booking.class))).thenReturn(bookingGet);

            BookingGet result = bookingService.findById(100L);

            assertThat(result).isEqualTo(bookingGet);
        }

        @Test
        void shouldThrowWhenBookingNotFound() {
            when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> bookingService.findById(999L))
                .isInstanceOf(BookingNotFoundException.class)
                .hasMessage("Booking not found with id: 999");
        }
    }

    @Nested
    @DisplayName("getAllBookings")
    class GetAllBookingsTests {

        @Test
        void shouldReturnAllBookings() {
            when(bookingRepository.findAll()).thenReturn(List.of(booking));
            when(bookingMapper.toDto(any(Booking.class))).thenReturn(bookingGet);

            List<BookingGet> result = bookingService.getAllBookings();

            assertThat(result).containsExactly(bookingGet);
        }
    }

    @Nested
    @DisplayName("getByUserId")
    class GetByUserIdTests {

        @Test
        void shouldReturnBookingsByUserId() {
            when(bookingRepository.findByUserId(1L)).thenReturn(List.of(booking));
            when(bookingMapper.toDto(any(Booking.class))).thenReturn(bookingGet);

            List<BookingGet> result = bookingService.getByUserId(1L);

            assertThat(result).containsExactly(bookingGet);
        }
    }

    @Nested
    @DisplayName("getByPaymentStatus")
    class GetByPaymentStatusTests {

        @Test
        void shouldReturnBookingsByPaymentStatus() {
            when(bookingRepository.findByPaymentStatus(PaymentStatus.Оплачено)).thenReturn(List.of(booking));
            when(bookingMapper.toDto(any(Booking.class))).thenReturn(bookingGet);

            List<BookingGet> result = bookingService.getByPaymentStatus(PaymentStatus.Оплачено);

            assertThat(result).containsExactly(bookingGet);
        }
    }

    @Nested
    @DisplayName("searchByDateRange")
    class SearchByDateRangeTests {

        @Test
        void shouldSearchBookingsByDateRange() {
            LocalDateTime start = LocalDateTime.of(2025, 6, 1, 0, 0);
            LocalDateTime end = LocalDateTime.of(2025, 6, 2, 0, 0);
            Pageable pageable = mock(Pageable.class);
            Page<Booking> page = new PageImpl<>(List.of(booking));

            when(bookingRepository.findByBookingDateBetween(start, end, pageable)).thenReturn(page);
            when(bookingMapper.toDto(any(Booking.class))).thenReturn(bookingGet);

            Page<BookingGet> result = bookingService.searchByDateRange(start, end, pageable);

            assertThat(result.getContent()).containsExactly(bookingGet);
        }

        @Test
        void shouldThrowWhenStartIsNull() {
            assertThatThrownBy(() -> bookingService.searchByDateRange(null, LocalDateTime.now(), mock(Pageable.class)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start and end dates are required");
        }

        @Test
        void shouldThrowWhenEndIsNull() {
            assertThatThrownBy(() -> bookingService.searchByDateRange(LocalDateTime.now(), null, mock(Pageable.class)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start and end dates are required");
        }

        @Test
        void shouldThrowWhenStartAfterEnd() {
            LocalDateTime start = LocalDateTime.of(2025, 6, 2, 0, 0);
            LocalDateTime end = LocalDateTime.of(2025, 6, 1, 0, 0);

            assertThatThrownBy(() -> bookingService.searchByDateRange(start, end, mock(Pageable.class)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date must be before end date");
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {

        @Test
        void shouldUpdateBookingSuccessfully() {
            BookingUpdate dto = new BookingUpdate(
                LocalDateTime.of(2025, 6, 3, 10, 0),
                600.0f,
                PaymentStatus.Обработка,
                PaymentMethod.Наличные,
                user
            );

            when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
            when(userRepository.existsById(1L)).thenReturn(true);
            when(bookingMapper.toDto(any(Booking.class))).thenReturn(bookingGet);
            when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

            BookingGet result = bookingService.update(100L, dto);

            assertThat(result).isNotNull();
            verify(bookingMapper).updateEntityFromDto(dto, booking);
            verify(bookingRepository).save(booking);
        }

        @Test
        void shouldThrowWhenUpdatingNonExistentBooking() {
            BookingUpdate dto = new BookingUpdate(
                LocalDateTime.now(),
                100.0f,
                PaymentStatus.Оплачено,
                PaymentMethod.Карта,
                user
            );
            when(bookingRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> bookingService.update(999L, dto))
                .isInstanceOf(BookingNotFoundException.class)
                .hasMessage("Booking not found with id: 999");
        }

        @Test
        void shouldThrowWhenUpdatedUserNotFound() {
            BookingUpdate dto = new BookingUpdate(
                LocalDateTime.now(),
                100.0f,
                PaymentStatus.Оплачено,
                PaymentMethod.Карта,
                user
            );
            when(bookingRepository.findById(100L)).thenReturn(Optional.of(booking));
            when(userRepository.existsById(1L)).thenReturn(false);

            assertThatThrownBy(() -> bookingService.update(100L, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("User not found with id: 1");
        }
    }

    @Nested
    @DisplayName("deleteById")
    class DeleteTests {

        @Test
        void shouldDeleteExistingBooking() {
            when(bookingRepository.existsById(100L)).thenReturn(true);

            bookingService.deleteById(100L);

            verify(bookingRepository).deleteById(100L);
        }

        @Test
        void shouldThrowWhenDeletingNonExistentBooking() {
            when(bookingRepository.existsById(999L)).thenReturn(false);

            assertThatThrownBy(() -> bookingService.deleteById(999L))
                .isInstanceOf(BookingNotFoundException.class)
                .hasMessage("Booking not found with id: 999");
        }
    }
}