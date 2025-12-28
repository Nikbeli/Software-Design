package com.reservio.reservio.users.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.reservio.reservio.auth.config.SessionStore;
import com.reservio.reservio.auth.dto.RegisterRequest;
import com.reservio.reservio.users.dto.*;
import com.reservio.reservio.users.entity.Role;
import com.reservio.reservio.users.entity.User;
import com.reservio.reservio.users.mapper.UserMapper;
import com.reservio.reservio.users.repository.UserRepository;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    @Autowired
    private final UserRepository userRepository;

    @Autowired
    private final UserMapper userMapper;

    @Autowired
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserGet register(RegisterRequest request) {
        validateRegistrationRequest(request);

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException(String.format("User with username %s already exists", request.email()));
        }

        String encodedPassword = passwordEncoder.encode(request.password());

        User user = new User();
        user.setEmail(request.email());
        user.setPassword(encodedPassword);
        user.setFullName(request.fullName().trim());
        user.setPhoneNumber(request.phoneNumber());
        user.setRole(Role.USER);

        User savedUser = userRepository.save(user);

        return userMapper.toDto(savedUser);
    }

    @Transactional
    public List<UserGet> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<UserGet> getUsersByRole(String roleName) {
        if (roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException("Role name must not be null or blank");
        }

        Role role;

        try {
            role = Role.valueOf(roleName.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Role name must not be null or blank");
        }

        return userRepository.findByRole(role).stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<UserGet> getAllUsersByRoleUser() {
        return userRepository.findByRole(Role.USER).stream()
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<UserGet> getOnlineUsers() {
        Set<String> onlineUsernames = new HashSet<>();

        // Проходим по всем HTTP-сессиям
        for (HttpSession session : SessionStore.getAllSessions().values()) {
            Object contextAttr = session.getAttribute(
                    "SPRING_SECURITY_CONTEXT" // имя константы — можно использовать строку
            );
            if (contextAttr instanceof SecurityContext) {
                Authentication auth = ((SecurityContext) contextAttr).getAuthentication();
                if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                    String username;
                    if (auth.getPrincipal() instanceof String) {
                        username = (String) auth.getPrincipal();
                    } else if (auth.getPrincipal() instanceof UserDetails) {
                        username = ((UserDetails) auth.getPrincipal()).getUsername();
                    } else {
                        continue;
                    }

                    // Проверяем, есть ли у него роль USER
                    boolean hasUserRole = auth.getAuthorities().stream()
                            .anyMatch(a -> "USER".equals(a.getAuthority()));

                    if (hasUserRole) {
                        onlineUsernames.add(username);
                    }
                }
            }
        }

        if (onlineUsernames.isEmpty()) {
            return List.of();
        }

        return userRepository.findByRole(Role.USER).stream()
                .filter(user -> onlineUsernames.contains(user.getEmail()))
                .map(userMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserGet getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalStateException("User not authenticated");
        }

        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found in DB: " + email));

        return userMapper.toDto(user);
    }

    @Transactional
    public UserGet getUserById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User Id must not be null");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        return userMapper.toDto(user);
    }

    @Transactional
    public UserGet updateUser(Long id, UserUpdate updateDto) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));

        validateUpdateRequest(updateDto);

        if (!existing.getEmail().equals(updateDto.email())) {
            throw new IllegalArgumentException("Email already" + updateDto.email());
        }

        existing.setEmail(updateDto.email());
        existing.setFullName(updateDto.fullName());
        existing.setPhoneNumber(updateDto.phoneNumber());

        return userMapper.toDto(userRepository.save(existing));
    }

    @Transactional
    public void deleteUser(Long id) {
        UserGet currentUser = getCurrentUser();

    if (!Role.ADMIN.equals(currentUser.role()) && !currentUser.id().equals(id)) {
        throw new SecurityException("Access denied");
    }

        userRepository.deleteById(id);
    }

    private void validateRegistrationRequest(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("RegisterRequest is null");
        }

        if (request.email() == null || request.email().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (request.fullName() == null || request.fullName().isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }
    }

    private void validateUpdateRequest(UserUpdate dto) {
        if (dto.email() == null || dto.email().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (dto.fullName() == null || dto.fullName().isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }
    }

    // Настройки админа из application.yml (опционально)
    @Value("${app.admin.email:admin@reservio.com}")
    private String adminEmail;

    @Value("${app.admin.password:admin}")
    private String adminPassword;

    @PostConstruct
    public void createAdminIfNotExists() {
        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setFullName("Администратор");

            userRepository.save(admin);
            System.out.println("✅ Администратор создан: " + adminEmail);
        } else {
            System.out.println("ℹ️ Администратор уже существует");
        }
    }
}
