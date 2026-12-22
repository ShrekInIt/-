package com.example.laba6ip.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Size(max = 20)
        String login,

        @NotBlank @Size(max = 72)
        String password
) {
}
