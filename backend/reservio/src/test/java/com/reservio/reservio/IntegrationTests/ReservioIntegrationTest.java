package com.reservio.reservio.IntegrationTests;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.reservio.reservio.booking.model.Booking;
import com.reservio.reservio.booking.model.PaymentMethod;
import com.reservio.reservio.booking.model.PaymentStatus;
import com.reservio.reservio.booking.repository.BookingRepository;
import com.reservio.reservio.offering.model.Offering;
import com.reservio.reservio.offering.model.TypeOffering;
import com.reservio.reservio.offering.repository.OfferingRepository;
import com.reservio.reservio.session.model.Session;
import com.reservio.reservio.session.repository.SessionRepository;
import com.reservio.reservio.ticket.model.Ticket;
import com.reservio.reservio.ticket.model.TicketStatus;
import com.reservio.reservio.ticket.repository.TicketRepository;
import com.reservio.reservio.users.entity.Role;
import com.reservio.reservio.users.entity.User;
import com.reservio.reservio.users.repository.UserRepository;

import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ReservioIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("reservio_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OfferingRepository offeringRepository;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @BeforeAll
    static void setUp() {
        assertThat(postgres.isRunning()).isTrue();
    }

    // ========================
    // USER TESTS
    // ========================

    @Test
    @Order(1)
    void shouldSaveAndFindUser() {
        // Given
        User user = new User();
        user.setEmail("user@example.com");
        user.setPassword("encodedPass");
        user.setFullName("Test User");
        user.setPhoneNumber("+1234567890");
        user.setRole(Role.USER);

        // When
        User saved = userRepository.save(user);
        User found = userRepository.findById(saved.getId()).orElse(null);

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getEmail()).isEqualTo("user@example.com");
        assertThat(found.getRole()).isEqualTo(Role.USER);
    }

    @Test
    @Order(2)
    void shouldFindUserByEmail() {
        User found = userRepository.findByEmail("user@example.com").orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getFullName()).isEqualTo("Test User");
    }

    // ========================
    // OFFERING TESTS
    // ========================

    @Test
    @Order(3)
    void shouldSaveAndFindOffering() {
        Offering offering = new Offering();
        offering.setTitle("Concert");
        offering.setDescription("Live music event");
        offering.setTypeOffering(TypeOffering.Концерт);

        Offering saved = offeringRepository.save(offering);
        Offering found = offeringRepository.findById(saved.getId()).orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getTitle()).isEqualTo("Concert");
        assertThat(found.getTypeOffering()).isEqualTo(TypeOffering.Концерт);
    }

    // ========================
    // SESSION TESTS
    // ========================

    @Test
    @Order(4)
    @Transactional
    void shouldSaveAndFindSession() {
        Offering offering = offeringRepository.findByTitle("Concert").orElseThrow();
        Session session = new Session();
        session.setLocation("Concert");
        session.setLocation("Hall A");
        session.setStartTime(LocalDateTime.of(2025, 12, 1, 19, 0));
        session.setEndTime(LocalDateTime.of(2025, 12, 1, 22, 0));
        session.setBasePrice(250.0f);
        session.setOffering(offering);

        Session saved = sessionRepository.save(session);
        Session found = sessionRepository.findById(saved.getId()).orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getLocation()).isEqualTo("Hall A");
        assertThat(found.getOffering().getTitle()).isEqualTo("Concert");
    }

    // ========================
    // BOOKING TESTS
    // ========================

    @Test
    @Order(5)
    @Transactional
    void shouldSaveAndFindBooking() {
        User user = new User();
        user.setEmail("user222@example.com");
        user.setPassword("pass");
        user.setFullName("Booking User");
        user.setRole(Role.USER);
        user = userRepository.save(user);
        User userfind = userRepository.findByEmail("user@example.com").orElseThrow();

        Booking booking = new Booking();
        booking.setBookingDate(LocalDateTime.now());
        booking.setTotalAmount(500.0f);
        booking.setPaymentStatus(PaymentStatus.Оплачено);
        booking.setPaymentMethod(PaymentMethod.Карта);
        booking.setUser(userfind);

        Booking saved = bookingRepository.save(booking);
        Booking found = bookingRepository.findById(saved.getId()).orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getUser().getEmail()).isEqualTo("user@example.com");
        assertThat(found.getPaymentStatus()).isEqualTo(PaymentStatus.Оплачено);
    }

    @Test
    @Order(6)
    void shouldSaveAndFindSessionWithOffering() {
        // Создаём Offering
        Offering offering = new Offering();
        offering.setTitle("Concert");
        offering.setDescription("Live music event");
        offering.setTypeOffering(TypeOffering.Киносеанс);
        offering = offeringRepository.save(offering);

        // Создаём Session
        Session session = new Session();
        session.setLocation("Hall A");
        session.setStartTime(LocalDateTime.of(2025, 12, 1, 19, 0));
        session.setEndTime(LocalDateTime.of(2025, 12, 1, 22, 0));
        session.setBasePrice(250.0f);
        session.setOffering(offering);
        session = sessionRepository.save(session);

        // Проверяем (в транзакции → lazy работает)
        assertThat(session.getOffering().getTitle()).isEqualTo("Concert");
    }

    @Test
    @Transactional
    void shouldFindByStatus() {
        // User
        User user = new User();
        user.setEmail("find-by-status@example.com");
        user.setFullName("Status Test User");
        user.setRole(Role.USER);
        user.setPassword("pass");
        user.setPhoneNumber("+1");
        user = userRepository.save(user);

        // Offering
        Offering offering = new Offering();
        offering.setTitle("Test Event");
        offering.setDescription("Desc");
        offering.setTypeOffering(TypeOffering.Концерт); // ← английский!
        offering = offeringRepository.save(offering);

        // Session
        Session session = new Session();
        session.setLocation("Room");
        session.setStartTime(LocalDateTime.now());
        session.setEndTime(LocalDateTime.now().plusHours(2));
        session.setBasePrice(100f);
        session.setOffering(offering);
        session = sessionRepository.save(session);

        // Booking
        Booking booking = new Booking();
        booking.setBookingDate(LocalDateTime.now());
        booking.setTotalAmount(100f);
        booking.setPaymentStatus(PaymentStatus.Оплачено); // ← английский!
        booking.setPaymentMethod(PaymentMethod.Карта);
        booking.setUser(user);
        booking = bookingRepository.save(booking);

        // Ticket
        Ticket ticket = new Ticket();
        ticket.setPrice(100f);
        ticket.setStatus(TicketStatus.Забронирован);
        ticket.setSeatsRow("A");
        ticket.setSeatsNumber("0");
        ticket.setBooking(booking);
        ticket.setSession(session);
        ticket = ticketRepository.save(ticket);

        // Проверка
        List<Ticket> tickets = ticketRepository.findByStatus(TicketStatus.Забронирован);
        assertThat(tickets).isNotEmpty();
        assertThat(tickets.get(0).getSeatsNumber()).isEqualTo("0");
    }

    // ========================
    // INTEGRATION: FULL CHAIN
    // ========================

    @Test
    @Transactional
    void shouldLoadFullBookingWithTicketsAndSessions() {
        // Создаём ВСЁ внутри теста
        User user = new User();
        user.setEmail("fullchain@example.com");
        user.setFullName("Full Chain User");
        user.setRole(Role.USER);
        user.setPassword("pass");
        user.setPhoneNumber("+1");
        user = userRepository.save(user);

        Offering offering = new Offering();
        offering.setTitle("Concert");
        offering.setTypeOffering(TypeOffering.Концерт);
        offering = offeringRepository.save(offering);

        Session session = new Session();
        session.setLocation("Hall A");
        session.setStartTime(LocalDateTime.now());
        session.setEndTime(LocalDateTime.now().plusHours(3));
        session.setBasePrice(250f);
        session.setOffering(offering);
        session = sessionRepository.save(session);

        Booking booking = new Booking();
        booking.setBookingDate(LocalDateTime.now());
        booking.setTotalAmount(250f);
        booking.setPaymentStatus(PaymentStatus.Оплачено);
        booking.setPaymentMethod(PaymentMethod.Карта);
        booking.setUser(user);
        booking = bookingRepository.save(booking);

        Ticket ticket = new Ticket();
        ticket.setPrice(250f);
        ticket.setStatus(TicketStatus.Забронирован);
        ticket.setSeatsRow("A");
        ticket.setSeatsNumber("1");
        ticket.setBooking(booking);
        ticket.setSession(session);
        ticket = ticketRepository.save(ticket);

        // Проверка
        List<Booking> bookings = bookingRepository.findByUserId(user.getId());
        assertThat(bookings).hasSize(1);

        List<Ticket> tickets = ticketRepository.findByBookingId(bookings.get(0).getId());
        assertThat(tickets).hasSize(1);
        assertThat(tickets.get(0).getSeatsNumber()).isEqualTo("1");
        assertThat(tickets.get(0).getSession().getOffering().getTitle()).isEqualTo("Concert");
        assertThat(tickets.get(0).getBooking().getUser().getFullName()).isEqualTo("Full Chain User");
    }
}
