package com.example.laba6ip.api.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record TeamProjectResponse(
        String teamName,
        UUID projectId,
        String projectName,
        long taskCount
) {
}
