package com.reservio.reservio.offering.controller;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.reservio.reservio.offering.dto.OfferingCreate;
import com.reservio.reservio.offering.dto.OfferingGet;
import com.reservio.reservio.offering.dto.OfferingUpdate;
import com.reservio.reservio.offering.service.OfferingService;

import java.util.List;

@RestController
@RequestMapping("/api/offerings")
@RequiredArgsConstructor
@Tag(name = "Offerings", description = "Управление бронируемыми предложениями: концерты, кино, перелёты и т.д.")
public class OfferingController {

    private final OfferingService offeringService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Создать новое предложение")
    @PostMapping
    public ResponseEntity<OfferingGet> create(@Valid @RequestBody OfferingCreate dto) {
        OfferingGet created = offeringService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfferingGet> getById(@PathVariable Long id) {
        OfferingGet offering = offeringService.getById(id);
        return ResponseEntity.ok(offering);
    }

    @GetMapping
    public ResponseEntity<List<OfferingGet>> getAllOffering() {
        List<OfferingGet> offerings = offeringService.getAllOfferings();
        return ResponseEntity.ok(offerings);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<OfferingGet>> searchByName(@RequestParam String name,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<OfferingGet> page = offeringService.searchByName(name, pageable);
        return ResponseEntity.ok(page);
    }

    @Operation(summary = "Получить предложения по типу")
    @GetMapping("/by-type")
    public ResponseEntity<List<OfferingGet>> getByType(@RequestParam String typeOffering) {
        List<OfferingGet> offerings = offeringService.getOfferingByType(typeOffering);
        return ResponseEntity.ok(offerings);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Обновить предложение")
    @PutMapping("/{id}")
    public ResponseEntity<OfferingGet> update(@PathVariable Long id,
            @Valid @RequestBody OfferingUpdate dto) {
        OfferingGet updated = offeringService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @Operation(summary = "Удалить предложение")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        offeringService.deleteById(id);
    }
}
