package com.wedora.backend.auth.dto;

public record RegisterResponse(
        Long userId,
        String fullName,
        String email,
        String message
) {
}
