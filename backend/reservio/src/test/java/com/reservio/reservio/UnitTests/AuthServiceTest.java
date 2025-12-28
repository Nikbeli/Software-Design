package com.reservio.reservio.UnitTests;

import com.reservio.reservio.auth.dto.LoginRequest;
import com.reservio.reservio.auth.service.AuthService;
import com.reservio.reservio.users.entity.Role;
import com.reservio.reservio.users.entity.User;
import com.reservio.reservio.users.mapper.UserMapper;
import com.reservio.reservio.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);
        user.setFullName("Test User");
        user.setPhoneNumber("+1234567890");
    }

    @Nested
    @DisplayName("authenticate")
    class AuthenticateTests {

        @Test
        void shouldAuthenticateSuccessfully() {
            LoginRequest request = new LoginRequest("test@example.com", "rawPassword", Role.USER);
            when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("rawPassword", "encodedPassword")).thenReturn(true);
            LoginRequest expectedLogin = new LoginRequest("test@example.com", "encodedPassword", Role.USER);
            when(userMapper.toGetUser(user)).thenReturn(expectedLogin);

            LoginRequest result = authService.authenticate(request);
            assertThat(result.email()).isEqualTo("test@example.com");
        }

        @Test
        void shouldThrowWhenUserNotFound() {
            LoginRequest request = new LoginRequest("unknown@example.com", "pass", Role.USER);
            when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.authenticate(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Invalid email or password");
        }

        @Test
        void shouldThrowWhenPasswordIsIncorrect() {
            LoginRequest request = new LoginRequest("test@example.com", "wrongPass", Role.USER);
            when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("wrongPass", "encodedPassword")).thenReturn(false);

            assertThatThrownBy(() -> authService.authenticate(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Invalid username or password");
        }
    }
}