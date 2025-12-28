package com.reservio.reservio.booking.dto;

import com.reservio.reservio.booking.model.PaymentMethod;

import jakarta.validation.constraints.NotNull;

public record PaymentUpdateRequest(@NotNull PaymentMethod paymentMethod) {}
