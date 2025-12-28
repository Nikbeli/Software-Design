package com.reservio.reservio.offering.dto;

import com.reservio.reservio.offering.model.TypeOffering;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OfferingCreate(@NotBlank String title, String description, @NotNull TypeOffering typeOffering) {}

