package com.accenture.carddemo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** DTOs for sign-on (COSGN00C equivalent). */
public final class AuthDtos {

    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank @Size(max = 8) String userId,
            @NotBlank @Size(max = 50) String password) {
    }

    public record LoginResponse(
            String token,
            String userId,
            String firstName,
            String lastName,
            String userType,
            long expiresInSeconds) {
    }
}
