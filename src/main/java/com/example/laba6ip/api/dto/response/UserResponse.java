package com.example.laba6ip.api.dto.response;

import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String login,
        List<String> roles,
        boolean blocked,
        UUID teamId,
        String teamName
) {
}
