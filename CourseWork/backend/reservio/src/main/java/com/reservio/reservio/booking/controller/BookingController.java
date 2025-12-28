package com.reservio.reservio.booking.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.reservio.reservio.booking.dto.BookingCreate;
import com.reservio.reservio.booking.dto.BookingGet;
import com.reservio.reservio.booking.dto.BookingUpdate;
import com.reservio.reservio.booking.dto.PaymentUpdateRequest;
import com.reservio.reservio.booking.model.PaymentStatus;
import com.reservio.reservio.booking.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings")
public class BookingController {
    
    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingGet> create(@Valid @RequestBody BookingCreate bookingCreate) {
        BookingGet booking = bookingService.create(bookingCreate);
        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<BookingGet>> getByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.getByUserId(userId));
    }

    @GetMapping("/status")
    public ResponseEntity<List<BookingGet>> getByPaymentStatus(@RequestParam PaymentStatus status) {
        return ResponseEntity.ok(bookingService.getByPaymentStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<BookingGet>> searchByDate(@RequestParam LocalDateTime start, @RequestParam LocalDateTime end,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(bookingService.searchByDateRange(start, end, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingGet> getById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<BookingGet>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @PutMapping("/{id}/payment")
    public ResponseEntity<BookingGet> updatePayment(@PathVariable Long id,  @RequestBody PaymentUpdateRequest request) {
        BookingGet updated = bookingService.updatePayment(id, request.paymentMethod());
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookingGet> update(@PathVariable Long id,
            @Valid @RequestBody BookingUpdate dto) {
        return ResponseEntity.ok(bookingService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookingService.deleteById(id);
    }
}
