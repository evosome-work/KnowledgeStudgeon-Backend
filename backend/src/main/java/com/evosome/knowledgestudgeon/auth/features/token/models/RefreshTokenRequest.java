package com.evosome.knowledgestudgeon.auth.features.token.models;

import jakarta.validation.constraints.NotBlank;

/** Тело POST /api/v1/auth/token. */
public record RefreshTokenRequest(
        @NotBlank(message = "must not be blank")
        String refreshToken
) {
}
