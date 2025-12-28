package com.reservio.reservio.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(@Email(regexp = ".+@.+\\..+", message = "Invalid email format") 
    String email, 
    @NotBlank(message = "Password cannot be empty")
    String password,
    String fullName, String phoneNumber) {}