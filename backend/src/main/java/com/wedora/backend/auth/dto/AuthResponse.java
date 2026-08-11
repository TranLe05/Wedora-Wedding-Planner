package com.wedora.backend.auth.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresIn,
        long refreshTokenExpiresIn,
        UserSummary user
) {
    public record UserSummary(
            Long id,
            String fullName,
            String email,
            String avatarUrl
    ) {
    }
}