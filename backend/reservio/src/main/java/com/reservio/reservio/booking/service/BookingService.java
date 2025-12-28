package com.reservio.reservio.booking.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.reservio.reservio.booking.dto.BookingCreate;
import com.reservio.reservio.booking.dto.BookingGet;
import com.reservio.reservio.booking.dto.BookingRequest;
import com.reservio.reservio.booking.dto.BookingUpdate;
import com.reservio.reservio.booking.exception.BookingNotFoundException;
import com.reservio.reservio.booking.mapper.BookingMapper;
import com.reservio.reservio.booking.model.Booking;
import com.reservio.reservio.booking.model.PaymentMethod;
import com.reservio.reservio.booking.model.PaymentStatus;
import com.reservio.reservio.booking.repository.BookingRepository;
import com.reservio.reservio.ticket.model.Ticket;
import com.reservio.reservio.ticket.model.TicketStatus;
import com.reservio.reservio.ticket.repository.TicketRepository;
import com.reservio.reservio.users.repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingService {

    @Autowired
    private final BookingRepository bookingRepository;

    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final BookingMapper bookingMapper;

    @Autowired
    private final TicketRepository ticketRepository;

    @Transactional
    public BookingGet create(BookingCreate bookingCreate) {
        validateCreate(bookingCreate);

        // Проверяем, что пользователь существует
        if (!userRepository.existsById(bookingCreate.user().getId())) {
            throw new IllegalArgumentException("User not found with id: " + bookingCreate.user().getId());
        }

        Booking entity = bookingMapper.toEntity(bookingCreate);
        entity.setBookingDate(LocalDateTime.now());
        entity.setTotalAmount(0);
        entity.setPaymentStatus(PaymentStatus.Обработка);
        Booking saved = bookingRepository.save(entity);
        return bookingMapper.toDto(saved);
    }

    @Transactional
    public BookingGet createRequest(BookingRequest bookingCreate) {
        validateCreateRequest(bookingCreate);

        // Проверяем, что пользователь существует
        if (!userRepository.existsById(bookingCreate.user().getId())) {
            throw new IllegalArgumentException("User not found with id: " + bookingCreate.user().getId());
        }

        Booking entity = bookingMapper.toEntityRequest(bookingCreate);
        Booking saved = bookingRepository.save(entity);
        return bookingMapper.toDto(saved);
    }

    @Transactional
    public List<BookingGet> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(bookingMapper::toDto)
                .toList();
    }

    @Transactional
    public List<BookingGet> getByUserId(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(bookingMapper::toDto)
                .toList();
    }

    @Transactional
    public List<BookingGet> getByPaymentStatus(PaymentStatus status) {
        return bookingRepository.findByPaymentStatus(status).stream()
                .map(bookingMapper::toDto)
                .toList();
    }

    @Transactional()
    public Page<BookingGet> searchByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates are required");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }

        Page<Booking> page = bookingRepository.findByBookingDateBetween(start, end, pageable);
        return page.map(bookingMapper::toDto);
    }

    @Transactional
    public BookingGet findById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + id));
        return bookingMapper.toDto(booking);
    }

    @Transactional
    public BookingGet updatePayment(Long bookingId, PaymentMethod method) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Бронирование не найдено"));

        // Обновляем билеты
        List<Ticket> tickets = ticketRepository.findByBookingId(bookingId);
        for (Ticket ticket : tickets) {
            ticket.setStatus(TicketStatus.Подтверждён);
        }

        ticketRepository.saveAll(tickets);

        float totalAmount = (float) tickets.stream()
                .mapToDouble(Ticket::getPrice).sum();

        // Обновляем бронирование
        booking.setPaymentMethod(method);
        booking.setPaymentStatus(PaymentStatus.Оплачено);
        booking.setTotalAmount(totalAmount);

        Booking saved = bookingRepository.save(booking);
        return bookingMapper.toDto(saved);
    }

    @Transactional
    public BookingGet update(Long id, BookingUpdate bookingUpdate) {
        validateUpdate(bookingUpdate);

        Booking existing = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found with id: " + id));

        if (!userRepository.existsById(bookingUpdate.user().getId())) {
            throw new IllegalArgumentException("User not found with id: " + bookingUpdate.user().getId());
        }

        bookingMapper.updateEntityFromDto(bookingUpdate, existing);
        Booking updated = bookingRepository.save(existing);
        return bookingMapper.toDto(updated);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!bookingRepository.existsById(id)) {
            throw new BookingNotFoundException("Booking not found with id: " + id);
        }

        bookingRepository.deleteById(id);
    }

    private void validateCreate(BookingCreate dto) {
        if (dto.user() == null)
            throw new IllegalArgumentException("Valid user is required");
    }

    private void validateCreateRequest(BookingRequest dto) {
        if (dto.user() == null) {
            throw new IllegalArgumentException("User is required");
        }

        if (dto.bookingDate() == null) {
            throw new IllegalArgumentException("Date is required");
        }

        if (dto.totalAmount() < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative");
        }

        if (dto.paymentStatus() == null) {
            throw new IllegalArgumentException("Payment status is required");
        }
        
        if (dto.paymentMethod() == null) {
            throw new IllegalArgumentException("Payment method is required");
        }
    }

    private void validateUpdate(BookingUpdate dto) {
        if (dto.bookingDate() == null)
            throw new IllegalArgumentException("Date is required");

        if (dto.totalAmount() < 0)
            throw new IllegalArgumentException("Total amount cannot be negative");

        if (dto.paymentStatus() == null)
            throw new IllegalArgumentException("Payment status is required");

        if (dto.paymentMethod() == null)
            throw new IllegalArgumentException("Payment method is required");

        if (dto.user() == null)
            throw new IllegalArgumentException("Valid user is required");
    }
}
