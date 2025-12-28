package com.reservio.reservio.session.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.reservio.reservio.offering.repository.OfferingRepository;
import com.reservio.reservio.session.dto.SessionCreate;
import com.reservio.reservio.session.dto.SessionGet;
import com.reservio.reservio.session.dto.SessionUpdate;
import com.reservio.reservio.session.exception.SessionNotFoundException;
import com.reservio.reservio.session.mapper.SessionMapper;
import com.reservio.reservio.session.model.Session;
import com.reservio.reservio.session.repository.SessionRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SessionService {

    @Autowired
    private final SessionRepository sessionRepository;

    @Autowired
    private final SessionMapper sessionMapper;

    @Autowired
    private final OfferingRepository offeringRepository;


    @Transactional
    public SessionGet create(SessionCreate sessionCreate) {
        validate(sessionCreate);

        // Проверим, что Offering существует
        if (!offeringRepository.existsById(sessionCreate.offering().getId())) {
            throw new IllegalArgumentException("Offering with id" + sessionCreate.offering().getId() + " does not exist");
        }

        Session entity = sessionMapper.toEntity(sessionCreate);
        Session saved = sessionRepository.save(entity);
        return sessionMapper.toDto(saved);
    }

    @Transactional
    public List<SessionGet> getAllSessions() {
        return sessionMapper.toDtoList(sessionRepository.findAll());
    }

    @Transactional
    public SessionGet getById(Long id) {
        Session session = sessionRepository.findById(id)
            .orElseThrow(() -> new SessionNotFoundException("Session not found with id: " + id));
        return sessionMapper.toDto(session);
    }

    @Transactional
    public Page<SessionGet> searchByLocation(String location, Pageable pageable) {
        Page<Session> page = sessionRepository.findByLocationContainingIgnoreCase(location, pageable);
        return page.map(sessionMapper::toDto);
    }

    @Transactional
    public List<SessionGet> getByOfferingId(Long offeringId) {
        return sessionMapper.toDtoList(sessionRepository.findByOfferingId(offeringId));
    }

    @Transactional
    public SessionGet update(Long id, SessionUpdate sessionUpdate) {
        validateUpdate(sessionUpdate);

        Session existing = sessionRepository.findById(id)
            .orElseThrow(() -> new SessionNotFoundException("Session not found with id: " + id));

        if (!offeringRepository.existsById(sessionUpdate.offering().getId())) {
            throw new IllegalArgumentException("Offering with id " + sessionUpdate.offering().getId() + " does not exist");
        }

        sessionMapper.updateEntityFromDto(sessionUpdate, existing);
        Session updated = sessionRepository.save(existing);
        return sessionMapper.toDto(updated);
    }

    @Transactional
    public void deleteById(Long id) {
        if (!sessionRepository.existsById(id)) {
            throw new SessionNotFoundException("Session not found with id: " + id);
        }

        sessionRepository.deleteById(id);
    }

    // --- Валидация ---
    private void validate(SessionCreate sessionCreate) {
        if (sessionCreate.location() == null || sessionCreate.location().isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }
        if (sessionCreate.startTime() == null || sessionCreate.endTime() == null) {
            throw new IllegalArgumentException("Start and end time are required");
        }
        if (!sessionCreate.startTime().isBefore(sessionCreate.endTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        if (sessionCreate.basePrice() < 0) {
            throw new IllegalArgumentException("Base price cannot be negative");
        }
        if (sessionCreate.offering() == null) {
            throw new IllegalArgumentException("Valid offering is required");
        }
    }

    private void validateUpdate(SessionUpdate sessionUpdate) {
        if (sessionUpdate.location() == null || sessionUpdate.location().isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }
        if (sessionUpdate.startTime() == null || sessionUpdate.endTime() == null) {
            throw new IllegalArgumentException("Start and end time are required");
        }
        if (!sessionUpdate.startTime().isBefore(sessionUpdate.endTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        if (sessionUpdate.basePrice() < 0) {
            throw new IllegalArgumentException("Base price cannot be negative");
        }
        if (sessionUpdate.offering() == null) {
            throw new IllegalArgumentException("Valid offering is required");
        }
    }
}
