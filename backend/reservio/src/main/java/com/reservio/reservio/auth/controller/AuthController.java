package com.reservio.reservio.auth.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reservio.reservio.auth.dto.LoginRequest;
import com.reservio.reservio.auth.dto.RegisterRequest;
import com.reservio.reservio.auth.service.AuthService;
import com.reservio.reservio.users.dto.UserGet;
import com.reservio.reservio.users.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserGet> register(@Valid @RequestBody RegisterRequest request) {
        UserGet user = userService.register(request);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginRequest> login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        LoginRequest user = authService.authenticate(request);

        // Создаём Authentication с principal
        GrantedAuthority authority = new SimpleGrantedAuthority(user.role().name());
        Authentication auth = new UsernamePasswordAuthenticationToken(
            user.email(), 
            null,
            List.of(authority));

        // Сохраняем в SecurityContext
        SecurityContextHolder.getContext().setAuthentication(auth);

        // Сохраняем в сессию
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                SecurityContextHolder.getContext());

        return ResponseEntity.ok(user);
    }

    @GetMapping("/me")
    public ResponseEntity<UserGet> getMe() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }
}
