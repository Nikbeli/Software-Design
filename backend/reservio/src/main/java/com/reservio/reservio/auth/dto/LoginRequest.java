package com.reservio.reservio.auth.dto;

import com.reservio.reservio.users.entity.Role;

public record LoginRequest(String email, String password, Role role) {}