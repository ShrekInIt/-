package com.example.laba6ip.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record TeamRequest(
        @NotBlank(message = "Название команды обязательно")
        @Size(min = 3, max = 100, message = "Название команды должно содержать от 3 до 100 символов")
        String name,

        @NotBlank(message = "Описание команды обязательно")
        @Size(max = 1000, message = "Описание команды не должно превышать 1000 символов")
        String description
) {
}
