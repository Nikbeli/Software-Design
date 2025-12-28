package com.reservio.reservio.UnitTests;

import com.reservio.reservio.offering.dto.OfferingCreate;
import com.reservio.reservio.offering.dto.OfferingGet;
import com.reservio.reservio.offering.dto.OfferingUpdate;
import com.reservio.reservio.offering.mapper.OfferingMapper;
import com.reservio.reservio.offering.model.Offering;
import com.reservio.reservio.offering.model.TypeOffering;
import com.reservio.reservio.offering.repository.OfferingRepository;
import com.reservio.reservio.offering.service.OfferingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferingServiceTest {

    @Mock
    private OfferingRepository offeringRepository;

    @Mock
    private OfferingMapper offeringMapper;

    @InjectMocks
    private OfferingService offeringService;

    private Offering offering;
    private OfferingGet offeringGet;

    @BeforeEach
    void setUp() {
        offering = new Offering();
        offering.setId(1L);
        offering.setTitle("Concert");
        offering.setDescription("Music event");
        offering.setTypeOffering(TypeOffering.Концерт);

        offeringGet = new OfferingGet(1L, "Concert", "Music event", TypeOffering.Киносеанс);
    }

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        void shouldCreateOfferingSuccessfully() {
            OfferingCreate dto = new OfferingCreate("Concert", "Music event", TypeOffering.Киносеанс);
            when(offeringRepository.findByTitle("Concert")).thenReturn(Optional.empty());
            when(offeringMapper.toEntity(dto)).thenReturn(offering);
            when(offeringRepository.save(offering)).thenReturn(offering);
            when(offeringMapper.toDto(offering)).thenReturn(offeringGet);

            OfferingGet result = offeringService.create(dto);
            assertThat(result).isEqualTo(offeringGet);
        }

        @Test
        void shouldThrowWhenTitleAlreadyExists() {
            OfferingCreate dto = new OfferingCreate("Concert", "Music", TypeOffering.Концерт);
            when(offeringRepository.findByTitle("Concert")).thenReturn(Optional.of(offering));

            assertThatThrownBy(() -> offeringService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Service with titleConcertalready exists");
        }
    }

    @Nested
    @DisplayName("getById")
    class GetByIdTests {

        @Test
        void shouldReturnOfferingById() {
            when(offeringRepository.findById(1L)).thenReturn(Optional.of(offering));
            when(offeringMapper.toDto(offering)).thenReturn(offeringGet);

            OfferingGet result = offeringService.getById(1L);
            assertThat(result).isEqualTo(offeringGet);
        }

        @Test
        void shouldThrowWhenNotFound() {
            when(offeringRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> offeringService.getById(999L))
                    .isInstanceOf(RuntimeException.class) // или OfferingNotFoundException
                    .hasMessageContaining("Service not found with id");
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {

        @Test
        void shouldUpdateOffering() {
            OfferingUpdate dto = new OfferingUpdate("Updated", "Desc", TypeOffering.Киносеанс);
            when(offeringRepository.findById(1L)).thenReturn(Optional.of(offering));
            when(offeringRepository.findByTitle("Updated")).thenReturn(Optional.empty());
            when(offeringRepository.save(offering)).thenReturn(offering);
            when(offeringMapper.toDto(offering)).thenReturn(offeringGet);

            OfferingGet result = offeringService.update(1L, dto);
            assertThat(result).isEqualTo(offeringGet);
        }

        @Test
        void shouldThrowOnDuplicateTitle() {
            OfferingUpdate dto = new OfferingUpdate("Concert2", "Desc", TypeOffering.Киносеанс);
            Offering existing2 = new Offering();
            existing2.setTitle("Concert2");
            when(offeringRepository.findById(1L)).thenReturn(Optional.of(offering));
            when(offeringRepository.findByTitle("Concert2")).thenReturn(Optional.of(existing2));

            assertThatThrownBy(() -> offeringService.update(1L, dto))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("already exists");
        }
    }

    @Nested
    @DisplayName("deleteById")
    class DeleteTests {

        @Test
        void shouldDeleteExistingOffering() {
            when(offeringRepository.existsById(1L)).thenReturn(true);
            offeringService.deleteById(1L);
            verify(offeringRepository).deleteById(1L);
        }

        @Test
        void shouldThrowWhenDeletingNonExistent() {
            when(offeringRepository.existsById(999L)).thenReturn(false);

            assertThatThrownBy(() -> offeringService.deleteById(999L))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Service not found with id");
        }
    }
}