package com.reservio.reservio.UnitTests;

import com.reservio.reservio.auth.config.SessionStore;
import com.reservio.reservio.auth.dto.RegisterRequest;
import com.reservio.reservio.users.dto.UserGet;
import com.reservio.reservio.users.entity.Role;
import com.reservio.reservio.users.entity.User;
import com.reservio.reservio.users.mapper.UserMapper;
import com.reservio.reservio.users.repository.UserRepository;
import com.reservio.reservio.users.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import jakarta.servlet.http.HttpSession;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserGet userGet;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setFullName("Test User");
        user.setPhoneNumber("+1234567890");
        user.setRole(Role.USER);
        user.setPassword("encodedPassword");

        userGet = new UserGet(1L, "test@example.com", "encodedPassword", "Test User", "+1234567890", Role.USER);
    }

    @Nested
    @DisplayName("register")
    class RegisterTests {

        @Test
        void shouldRegisterNewUserSuccessfully() {
            RegisterRequest request = new RegisterRequest("test@example.com", "Test User", "+1234567890",
                    "password123");
            when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
            when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
            when(userRepository.save(any(User.class))).thenReturn(user);
            when(userMapper.toDto(user)).thenReturn(userGet);

            UserGet result = userService.register(request);

            assertThat(result).isEqualTo(userGet);
        }

        @Test
        void shouldThrowWhenEmailAlreadyExists() {
            RegisterRequest request = new RegisterRequest("existing@example.com", "Test", "+123", "pass");
            when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

            assertThatThrownBy(() -> userService.register(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("User with username existing@example.com already exists");
        }

        @Test
        void shouldThrowOnNullRequest() {
            assertThatThrownBy(() -> userService.register(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("RegisterRequest is null");
        }

        @Test
        void shouldThrowOnBlankEmail() {
            RegisterRequest request = new RegisterRequest("", "Test", "+123", "pass");
            assertThatThrownBy(() -> userService.register(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Email is required");
        }

        @Test
        void shouldThrowOnBlankFullName() {
            RegisterRequest request = new RegisterRequest("test@example.com", "test", "", "+123");
            assertThatThrownBy(() -> userService.register(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Full name is required");
        }
    }

    @Nested
    @DisplayName("getAllUsers")
    class GetAllUsersTests {

        @Test
        void shouldReturnAllUsers() {
            when(userRepository.findAll()).thenReturn(List.of(user));
            when(userMapper.toDto(user)).thenReturn(userGet);

            List<UserGet> result = userService.getAllUsers();
            assertThat(result).containsExactly(userGet);
        }
    }

    @Nested
    @DisplayName("getUsersByRole")
    class GetUsersByRoleTests {

        @Test
        void shouldReturnUsersByValidRole() {
            when(userRepository.findByRole(Role.USER)).thenReturn(List.of(user));
            when(userMapper.toDto(user)).thenReturn(userGet);

            List<UserGet> result = userService.getUsersByRole("USER");
            assertThat(result).containsExactly(userGet);
        }

        @Test
        void shouldThrowOnNullRole() {
            assertThatThrownBy(() -> userService.getUsersByRole(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Role name must not be null or blank");
        }

        @Test
        void shouldThrowOnBlankRole() {
            assertThatThrownBy(() -> userService.getUsersByRole("   "))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Role name must not be null or blank");
        }

        @Test
        void shouldThrowOnInvalidRoleName() {
            assertThatThrownBy(() -> userService.getUsersByRole("INVALID"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Role name must not be null or blank");
        }
    }

    @Nested
    @DisplayName("getUserById")
    class GetUserByIdTests {

        @Test
        void shouldThrowOnNonExistentUser() {
            when(userRepository.findById(999L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> userService.getUserById(999L))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("User not found with id: 999");
        }

        @Test
        void shouldThrowOnNullId() {
            assertThatThrownBy(() -> userService.getUserById(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("User Id must not be null");
        }
    }

    @Nested
    @DisplayName("getOnlineUsers")
    class GetOnlineUsersTests {

        @Test
        void shouldReturnOnlineUsersWithRoleUser() {
            HttpSession session = mock(HttpSession.class);
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);
            UserDetails userDetails = mock(UserDetails.class);

            when(userDetails.getUsername()).thenReturn("test@example.com");
            when(authentication.getPrincipal()).thenReturn(userDetails);
            when(authentication.isAuthenticated()).thenReturn(true);

            // 👇 КОРРЕКТНЫЙ СПОСОБ: используем SimpleGrantedAuthority
            when(authentication.getAuthorities()).thenAnswer(invocation -> List.of(new SimpleGrantedAuthority("USER")));

            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(session.getAttribute("SPRING_SECURITY_CONTEXT")).thenReturn(securityContext);

            Map<String, HttpSession> sessions = Map.of("1", session);

            try (MockedStatic<SessionStore> mocked = mockStatic(SessionStore.class)) {
                mocked.when(SessionStore::getAllSessions).thenReturn(sessions);
                when(userRepository.findByRole(Role.USER)).thenReturn(List.of(user));
                when(userMapper.toDto(user)).thenReturn(userGet);

                List<UserGet> result = userService.getOnlineUsers();
                assertThat(result).containsExactly(userGet);
            }
        }

        @Test
        void shouldReturnEmptyListWhenNoSessions() {
            try (MockedStatic<SessionStore> mocked = mockStatic(SessionStore.class)) {
                mocked.when(SessionStore::getAllSessions).thenReturn(Map.of());
                List<UserGet> result = userService.getOnlineUsers();
                assertThat(result).isEmpty();
            }
        }

        @Test
        void shouldSkipAnonymousUser() {
            HttpSession session = mock(HttpSession.class);
            SecurityContext securityContext = mock(SecurityContext.class);
            Authentication authentication = mock(Authentication.class);

            when(authentication.getPrincipal()).thenReturn("anonymousUser");
            when(authentication.isAuthenticated()).thenReturn(true);
            when(securityContext.getAuthentication()).thenReturn(authentication);
            when(session.getAttribute("SPRING_SECURITY_CONTEXT")).thenReturn(securityContext);

            Map<String, HttpSession> sessions = Map.of("1", session);

            try (MockedStatic<SessionStore> mocked = mockStatic(SessionStore.class)) {
                mocked.when(SessionStore::getAllSessions).thenReturn(sessions);
                List<UserGet> result = userService.getOnlineUsers();
                assertThat(result).isEmpty();
            }
        }
    }
}