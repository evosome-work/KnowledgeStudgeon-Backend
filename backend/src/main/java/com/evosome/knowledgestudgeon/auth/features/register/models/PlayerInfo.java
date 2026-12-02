package com.evosome.knowledgestudgeon.auth.features.register.models;

import java.util.UUID;

/** Публичная часть игрока в ответе регистрации. */
public record PlayerInfo(UUID id, String nickname) {
}
