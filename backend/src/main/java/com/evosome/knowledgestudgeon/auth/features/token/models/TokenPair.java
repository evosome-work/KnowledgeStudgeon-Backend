package com.evosome.knowledgestudgeon.auth.features.token.models;

/** Пара токенов в формате ответа API (tokenType/expiresIn фиксированы контрактом). */
public record TokenPair(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {

    public static TokenPair of(String accessToken, String refreshToken, long accessTtlSeconds) {
        return new TokenPair(accessToken, refreshToken, "Bearer", accessTtlSeconds);
    }
}
