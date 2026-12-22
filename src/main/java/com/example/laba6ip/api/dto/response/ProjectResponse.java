package com.example.laba6ip.api.dto.response;

import com.example.laba6ip.api.enums.ProjectStatus;
import lombok.Builder;

import java.util.UUID;

@Builder
public record ProjectResponse(
        UUID id,
        String name,
        String description,
        ProjectStatus status
) {
}
