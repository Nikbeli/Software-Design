package com.reservio.reservio.UnitTests;

import com.reservio.reservio.offering.model.Offering;
import com.reservio.reservio.offering.repository.OfferingRepository;
import com.reservio.reservio.session.dto.SessionCreate;
import com.reservio.reservio.session.dto.SessionGet;
import com.reservio.reservio.session.dto.SessionUpdate;
import com.reservio.reservio.session.exception.SessionNotFoundException;
import com.reservio.reservio.session.mapper.SessionMapper;
import com.reservio.reservio.session.model.Session;
import com.reservio.reservio.session.repository.SessionRepository;
import com.reservio.reservio.session.service.SessionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SessionServiceTest {

    private SessionRepository sessionRepository;
    private SessionMapper sessionMapper;
    private OfferingRepository offeringRepository;
    private SessionService sessionService;

    private Session session;
    private SessionGet sessionGet;
    private Offering offering;

    @BeforeEach
    void setUp() {
        sessionRepository = mock(SessionRepository.class);
        sessionMapper = mock(SessionMapper.class);
        offeringRepository = mock(OfferingRepository.class);
        sessionService = new SessionService(sessionRepository, sessionMapper, offeringRepository);

        offering = new Offering();
        offering.setId(1L);

        session = new Session();
        session.setId(100L);
        session.setLocation("Hall A");
        session.setStartTime(LocalDateTime.of(2025, 6, 1, 18, 0));
        session.setEndTime(LocalDateTime.of(2025, 6, 1, 20, 0));
        session.setBasePrice(150.0f);
        session.setOffering(offering);

        sessionGet = new SessionGet(100L, "Hall A", session.getStartTime(), session.getEndTime(), 1500f, offering);
    }

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        void shouldCreateSessionSuccessfully() {
            SessionCreate dto = new SessionCreate(
                    "Hall A",
                    LocalDateTime.of(2025, 6, 1, 18, 0),
                    LocalDateTime.of(2025, 6, 1, 20, 0),
                    150.0f,
                    offering);

            when(offeringRepository.existsById(1L)).thenReturn(true);
            when(sessionMapper.toEntity(dto)).thenReturn(session);
            when(sessionRepository.save(session)).thenReturn(session);
            when(sessionMapper.toDto(session)).thenReturn(sessionGet);

            SessionGet result = sessionService.create(dto);

            assertThat(result).isEqualTo(sessionGet);
            verify(offeringRepository).existsById(1L);
            verify(sessionRepository).save(any(Session.class));
        }

        @Test
        void shouldThrowWhenOfferingDoesNotExist() {
            SessionCreate dto = new SessionCreate("Hall A", LocalDateTime.now(), LocalDateTime.now().plusHours(2),
                    100.0f, offering);
            when(offeringRepository.existsById(1L)).thenReturn(false);

            assertThatThrownBy(() -> sessionService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Offering with id1 does not exist");
        }

        @Test
        void shouldThrowOnBlankLocation() {
            SessionCreate dto = new SessionCreate("", LocalDateTime.now(), LocalDateTime.now().plusHours(1), 100.0f,
                    offering);
            when(offeringRepository.existsById(1L)).thenReturn(true);

            assertThatThrownBy(() -> sessionService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Location is required");
        }

        @Test
        void shouldThrowWhenStartTimeNotBeforeEndTime() {
            LocalDateTime now = LocalDateTime.now();
            SessionCreate dto = new SessionCreate("Hall A", now, now, 100.0f, offering);
            when(offeringRepository.existsById(1L)).thenReturn(true);

            assertThatThrownBy(() -> sessionService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Start time must be before end time");
        }

        @Test
        void shouldThrowOnNegativePrice() {
            SessionCreate dto = new SessionCreate("Hall A", LocalDateTime.now(), LocalDateTime.now().plusHours(1),
                    -10.0f, offering);
            when(offeringRepository.existsById(1L)).thenReturn(true);

            assertThatThrownBy(() -> sessionService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Base price cannot be negative");
        }
    }

    @Nested
    @DisplayName("getById")
    class GetByIdTests {

        @Test
        void shouldReturnSessionById() {
            when(sessionRepository.findById(100L)).thenReturn(Optional.of(session));
            when(sessionMapper.toDto(session)).thenReturn(sessionGet);

            SessionGet result = sessionService.getById(100L);

            assertThat(result).isEqualTo(sessionGet);
        }

        @Test
        void shouldThrowWhenSessionNotFound() {
            when(sessionRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sessionService.getById(999L))
                    .isInstanceOf(SessionNotFoundException.class)
                    .hasMessage("Session not found with id: 999");
        }
    }

    @Nested
    @DisplayName("getAllSessions")
    class GetAllSessionsTests {

        @Test
        void shouldReturnAllSessions() {
            when(sessionRepository.findAll()).thenReturn(List.of(session));
            when(sessionMapper.toDtoList(List.of(session))).thenReturn(List.of(sessionGet));

            List<SessionGet> result = sessionService.getAllSessions();

            assertThat(result).containsExactly(sessionGet);
        }
    }

    @Nested
    @DisplayName("getByOfferingId")
    class GetByOfferingIdTests {

        @Test
        void shouldReturnSessionsByOfferingId() {
            when(sessionRepository.findByOfferingId(1L)).thenReturn(List.of(session));
            when(sessionMapper.toDtoList(List.of(session))).thenReturn(List.of(sessionGet));

            List<SessionGet> result = sessionService.getByOfferingId(1L);

            assertThat(result).containsExactly(sessionGet);
        }
    }

    @Nested
    @DisplayName("searchByLocation")
    class SearchByLocationTests {

        @Test
        void shouldSearchSessionsByLocation() {
            Pageable pageable = mock(Pageable.class);
            Page<Session> page = new PageImpl<>(List.of(session));

            when(sessionRepository.findByLocationContainingIgnoreCase("Hall", pageable)).thenReturn(page);
            when(sessionMapper.toDto(session)).thenReturn(sessionGet);

            Page<SessionGet> result = sessionService.searchByLocation("Hall", pageable);

            assertThat(result.getContent()).containsExactly(sessionGet);
        }
    }

    @Nested
    @DisplayName("update")
    class UpdateTests {

        @Test
        void shouldUpdateSessionSuccessfully() {
            SessionUpdate dto = new SessionUpdate(
                    "Hall B",
                    LocalDateTime.of(2025, 6, 2, 19, 0),
                    LocalDateTime.of(2025, 6, 2, 21, 0),
                    200.0f,
                    offering);

            when(sessionRepository.findById(100L)).thenReturn(Optional.of(session));
            when(offeringRepository.existsById(1L)).thenReturn(true);
            when(sessionMapper.toDto(any(Session.class))).thenReturn(sessionGet); // ← any()
            when(sessionRepository.save(any(Session.class))).thenReturn(session); // ← важно!

            SessionGet result = sessionService.update(100L, dto);

            assertThat(result).isNotNull(); // ← теперь не null
            verify(sessionMapper).updateEntityFromDto(dto, session);
            verify(sessionRepository).save(session);
        }

        @Test
        void shouldThrowWhenUpdatingNonExistentSession() {
            SessionUpdate dto = new SessionUpdate("Hall", LocalDateTime.now(), LocalDateTime.now().plusHours(1), 100.0f,
                    offering);
            when(sessionRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sessionService.update(999L, dto))
                    .isInstanceOf(SessionNotFoundException.class)
                    .hasMessage("Session not found with id: 999");
        }

        @Test
        void shouldThrowWhenUpdatedOfferingDoesNotExist() {
            SessionUpdate dto = new SessionUpdate("Hall", LocalDateTime.now(), LocalDateTime.now().plusHours(1), 100.0f,
                    offering);
            when(sessionRepository.findById(100L)).thenReturn(Optional.of(session));
            when(offeringRepository.existsById(1L)).thenReturn(false);

            assertThatThrownBy(() -> sessionService.update(100L, dto))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Offering with id 1 does not exist");
        }
    }

    @Nested
    @DisplayName("deleteById")
    class DeleteTests {

        @Test
        void shouldDeleteExistingSession() {
            when(sessionRepository.existsById(100L)).thenReturn(true);

            sessionService.deleteById(100L);

            verify(sessionRepository).deleteById(100L);
        }

        @Test
        void shouldThrowWhenDeletingNonExistentSession() {
            when(sessionRepository.existsById(999L)).thenReturn(false);

            assertThatThrownBy(() -> sessionService.deleteById(999L))
                    .isInstanceOf(SessionNotFoundException.class)
                    .hasMessage("Session not found with id: 999");
        }
    }
}