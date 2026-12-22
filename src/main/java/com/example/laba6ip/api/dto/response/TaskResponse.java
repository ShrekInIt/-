package com.example.laba6ip.api.dto.response;

import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import lombok.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record TaskResponse(
        UUID id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate,
        UUID projectId,
        UUID teamId,
        UUID assigneeId,
        String assigneeLogin
) {
}