package com.reservio.reservio.session.dto;

import java.time.LocalDateTime;

import com.reservio.reservio.offering.model.Offering;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record SessionCreate(@NotBlank String location, @NotNull LocalDateTime startTime, LocalDateTime endTime, @PositiveOrZero float basePrice, @NotNull Offering offering) {}