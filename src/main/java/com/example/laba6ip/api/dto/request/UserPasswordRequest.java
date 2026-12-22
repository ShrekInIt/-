package com.example.laba6ip.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserPasswordRequest(
        @NotBlank @Size(max = 72)
        String oldPassword,

        @NotBlank @Size(min = 3, max = 72)
        String newPassword,

        @NotBlank @Size(min = 3, max = 72)
        String newPasswordConfirm
) {
}
