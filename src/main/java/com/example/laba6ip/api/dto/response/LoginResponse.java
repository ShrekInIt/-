package com.example.laba6ip.api.dto.response;

public record LoginResponse(
        String accessToken,
        long expiresIn
) {
}
