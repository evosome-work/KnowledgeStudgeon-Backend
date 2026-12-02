package com.evosome.knowledgestudgeon.auth.features.register.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Тело POST /api/v1/accounts: `{ "nickname": "player" }`. */
public record RegisterRequest(
        @NotNull(message = "is required")
        @NotBlank(message = "must not be blank")
        String nickname
) {
}
