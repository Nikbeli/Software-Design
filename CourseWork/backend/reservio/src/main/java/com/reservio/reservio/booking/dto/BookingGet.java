package com.reservio.reservio.booking.dto;

import java.time.LocalDateTime;

import com.reservio.reservio.booking.model.PaymentMethod;
import com.reservio.reservio.booking.model.PaymentStatus;
import com.reservio.reservio.users.entity.User;

public record BookingGet(long id, LocalDateTime bookingDate, float totalAmount, PaymentStatus paymentStatus, PaymentMethod paymentMethod, User user) {}