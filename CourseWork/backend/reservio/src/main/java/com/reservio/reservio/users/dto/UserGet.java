package com.reservio.reservio.users.dto;

import com.reservio.reservio.users.entity.Role;

public record UserGet(Long id, String email, String password, String fullName, String phoneNumber, Role role) {}