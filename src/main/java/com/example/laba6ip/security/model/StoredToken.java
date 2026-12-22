package com.example.laba6ip.security.model;

import java.time.Instant;
import java.util.UUID;

public record StoredToken(
        UUID userId,
        String username,
        String familyId,
        Instant expiresAt,
        Instant usedAt
) {
}
