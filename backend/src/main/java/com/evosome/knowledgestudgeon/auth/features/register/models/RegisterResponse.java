package com.evosome.knowledgestudgeon.auth.features.register.models;

import com.evosome.knowledgestudgeon.auth.features.token.models.TokenPair;

/** Ответ 201 на POST /api/v1/accounts. */
public record RegisterResponse(
        PlayerInfo player,
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {

    public static RegisterResponse of(PlayerInfo player, TokenPair pair) {
        return new RegisterResponse(player, pair.accessToken(), pair.refreshToken(),
                pair.tokenType(), pair.expiresIn());
    }
}
