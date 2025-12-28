package com.reservio.reservio.booking.dto;

import com.reservio.reservio.users.entity.User;

import jakarta.validation.constraints.NotNull;

public record BookingCreate(@NotNull User user) {}
