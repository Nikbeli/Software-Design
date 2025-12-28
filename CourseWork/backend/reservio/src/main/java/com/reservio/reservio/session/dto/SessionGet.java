package com.reservio.reservio.session.dto;

import java.time.LocalDateTime;

import com.reservio.reservio.offering.model.Offering;

public record SessionGet(Long id, String location, LocalDateTime startTime, LocalDateTime endTime, float basePrice, Offering offering) {} 