package com.example.laba6ip.api.dto.request;

import com.example.laba6ip.api.enums.TaskPriority;
import com.example.laba6ip.api.enums.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record TaskRequest(
        @NotBlank(message = "Название задачи обязательно")
        @Size(min = 3, max = 255, message = "Название задачи должно содержать от 3 до 255 символов")
        String title,

        @NotBlank(message = "Описание задачи обязательно")
        @Size(max = 1000, message = "Описание задачи не должно превышать 1000 символов")
        String description,

        @NotNull(message = "Статус задачи обязателен")
        TaskStatus status,

        @NotNull(message = "Приоритет задачи обязателен")
        TaskPriority priority,

        @NotNull(message = "Срок выполнения обязателен")
        @FutureOrPresent(message = "Срок выполнения не может быть в прошлом")
        LocalDate dueDate,

        @NotNull(message = "Проект обязателен")
        UUID projectId,

        @NotNull(message = "Команда обязательна")
        UUID teamId
) {
}
