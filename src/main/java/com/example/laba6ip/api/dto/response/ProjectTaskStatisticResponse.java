package com.example.laba6ip.api.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record ProjectTaskStatisticResponse(
        UUID projectId,
        long taskCount
) {
}
