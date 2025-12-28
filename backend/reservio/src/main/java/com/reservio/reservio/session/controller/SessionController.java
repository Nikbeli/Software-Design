package com.reservio.reservio.session.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.reservio.reservio.session.dto.SessionCreate;
import com.reservio.reservio.session.dto.SessionGet;
import com.reservio.reservio.session.dto.SessionUpdate;
import com.reservio.reservio.session.service.SessionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sessions")
public class SessionController {
    
    private final SessionService sessionService;
    
    @PostMapping
    public ResponseEntity<SessionGet> create(@RequestBody SessionCreate sessionCreate) {
        SessionGet session = sessionService.create(sessionCreate);
        return ResponseEntity.status(HttpStatus.CREATED).body(session);    
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionGet> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<SessionGet>> getAll() {
        return ResponseEntity.ok(sessionService.getAllSessions());
    }

    @GetMapping("/by-offering/{offeringId}")
    public ResponseEntity<List<SessionGet>> getByOffering(@PathVariable Long offeringId) {
        return ResponseEntity.ok(sessionService.getByOfferingId(offeringId));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<SessionGet>> searchByLocation(@RequestParam String location, @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(sessionService.searchByLocation(location, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SessionGet> update(@PathVariable Long id, @Valid @RequestBody SessionUpdate dto) {
        return ResponseEntity.ok(sessionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        sessionService.deleteById(id);
    }
}
