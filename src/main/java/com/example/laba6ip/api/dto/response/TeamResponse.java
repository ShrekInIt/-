package com.example.laba6ip.api.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record TeamResponse(
        UUID id,
        String name,
        String description
) {
}
