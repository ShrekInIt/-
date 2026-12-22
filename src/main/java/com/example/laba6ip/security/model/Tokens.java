package com.example.laba6ip.security.model;

public record Tokens(
        String accessToken,
        String refreshToken,
        long expiresIn
) {
}
