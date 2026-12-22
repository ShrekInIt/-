package com.example.laba6ip.api.dto.request;

import jakarta.validation.constraints.NotNull;

public record UserBlockRequest(
        @NotNull Boolean blocked
) {
}
