package com.example.laba6ip.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record UserRequest(
        @NotBlank @Size(min = 3, max = 20)
        @Pattern(regexp = "^[a-zA-Z0-9_.-]+$")
        String login,

        @NotBlank @Size(min = 3, max = 72)
        String password,

        @NotBlank @Size(min = 3, max = 72)
        String passwordConfirm,

        @NotNull UUID teamId
) {
}
