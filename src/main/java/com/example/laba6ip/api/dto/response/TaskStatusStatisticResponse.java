package com.example.laba6ip.api.dto.response;

import com.example.laba6ip.api.enums.TaskStatus;
import lombok.Builder;

@Builder
public record TaskStatusStatisticResponse(
        TaskStatus status,
        long taskCount
) {
}
