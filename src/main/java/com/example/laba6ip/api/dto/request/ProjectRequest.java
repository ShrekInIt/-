package com.example.laba6ip.api.dto.request;

import com.example.laba6ip.api.enums.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record ProjectRequest(
        @NotBlank(message = "Название проекта обязательно")
        @Size(min = 3, max = 100, message = "Название проекта должно содержать от 3 до 100 символов")
        String name,

        @NotBlank(message = "Описание проекта обязательно")
        @Size(max = 1000, message = "Описание проекта не должно превышать 1000 символов")
        String description,

        @NotNull(message = "Статус проекта обязателен")
        ProjectStatus status
) {
}
