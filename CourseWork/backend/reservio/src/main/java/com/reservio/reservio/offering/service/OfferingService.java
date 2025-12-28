package com.reservio.reservio.offering.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.reservio.reservio.offering.dto.OfferingCreate;
import com.reservio.reservio.offering.dto.OfferingGet;
import com.reservio.reservio.offering.dto.OfferingUpdate;
import com.reservio.reservio.offering.exception.OfferingAlreadyExistsException;
import com.reservio.reservio.offering.exception.OfferingNotFoundException;
import com.reservio.reservio.offering.mapper.OfferingMapper;
import com.reservio.reservio.offering.model.Offering;
import com.reservio.reservio.offering.model.TypeOffering;
import com.reservio.reservio.offering.repository.OfferingRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class OfferingService {
    
    @Autowired
    private final OfferingRepository offeringRepository;

    @Autowired
    private final OfferingMapper serviceMapper;

    @Transactional
    public OfferingGet create(OfferingCreate serviceCreate) {
        validateName(serviceCreate.title());
        ensureServiceDoesNotWxist(serviceCreate.title());

        Offering entity = serviceMapper.toEntity(serviceCreate);
        Offering saved = offeringRepository.save(entity);
        return serviceMapper.toDto(saved);
    }

    @Transactional
    public List<OfferingGet> getAllOfferings() {
        return offeringRepository.findAll().stream()
            .map(serviceMapper::toDto)
            .toList();
    }

    @Transactional()
    public OfferingGet getById(Long id) {
        Offering offering = offeringRepository.findById(id)
                .orElseThrow(() -> new OfferingNotFoundException("Service not found with id: " + id));
        return serviceMapper.toDto(offering);
    }

    @Transactional
    public Page<OfferingGet> searchByName(String title, Pageable pageable) {
        Page<Offering> page = offeringRepository.findByTitleContainingIgnoreCase(title, pageable);
        return page.map(serviceMapper::toDto);
    }

    @Transactional
    public List<OfferingGet> getOfferingByType(String typeName) {
        if (typeName == null || typeName.isBlank()) {
            throw new IllegalArgumentException("Type name must not be null or blank");
        }

        TypeOffering type;

        try {
            type = TypeOffering.valueOf(typeName.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Type name must not be null or blank");
        }

        return offeringRepository.findByTypeOffering(type).stream()
                .map(serviceMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public OfferingGet update(Long id, OfferingUpdate dto) {
        validateName(dto.title());

        Offering existing = offeringRepository.findById(id)
                .orElseThrow(() -> new OfferingNotFoundException("Service not found with id: " + id));

        // Проверяем дубликат по имени, если имя меняется
        if (!existing.getTitle().equals(dto.title()) && offeringRepository.findByTitle(dto.title()).isPresent()) {
            throw new OfferingAlreadyExistsException("Service with name '" + dto.title() + "' already exists");
        }

        // Обновляем поля
        existing.setTitle(dto.title());
        existing.setDescription(dto.description());
        existing.setTypeOffering(dto.typeOffering());

        Offering updated = offeringRepository.save(existing);
        return serviceMapper.toDto(updated);
    }

    public void deleteById(Long id) {
        if (!offeringRepository.existsById(id)) {
            throw new OfferingNotFoundException("Service not found with id: " + id);
        }
        
        offeringRepository.deleteById(id);
    }

    // --- Валидация ---
    private void validateName(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Service title cannot be null or empty");
        }
    }

    private void ensureServiceDoesNotWxist(String title) {
        if (offeringRepository.findByTitle(title).isPresent()) {
            throw new IllegalArgumentException("Service with title" + title + "already exists");
        } 
    }
}
