package com.team1.deskapi.user.dtos.auth;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        long expiresIn
) {
}
