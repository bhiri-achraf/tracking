package com.tracking.tracking.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
