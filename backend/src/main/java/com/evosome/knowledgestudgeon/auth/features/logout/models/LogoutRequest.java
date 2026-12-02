package com.evosome.knowledgestudgeon.auth.features.logout.models;

import jakarta.validation.constraints.NotBlank;

/** Тело POST /api/v1/auth/logout. */
public record LogoutRequest(
        @NotBlank(message = "must not be blank")
        String refreshToken
) {
}
