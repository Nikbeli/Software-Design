package com.reservio.reservio.offering.controller;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reservio.reservio.offering.model.TypeOffering;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/offerings")
public class TypeOfferingController {
    @GetMapping("/typeOffering")
    public ResponseEntity<List<String>> getOfferings() {
        List<String> categories = Arrays.stream(TypeOffering.values())
                .map(Enum::name)
                .collect(Collectors.toList());
        return ResponseEntity.ok(categories);
    }    
}