package com.reservio.reservio.booking.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.reservio.reservio.booking.model.Booking;
import com.reservio.reservio.booking.model.PaymentStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long>, JpaSpecificationExecutor<Booking> {
    List<Booking> findByUserId(Long userId);

    List<Booking> findByPaymentStatus(PaymentStatus status);
    
    Page<Booking> findByBookingDateBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);
}
