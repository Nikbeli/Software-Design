package com.reservio.reservio.offering.dto;

import com.reservio.reservio.offering.model.TypeOffering;

public record OfferingUpdate(String title, String description, TypeOffering typeOffering) {}
