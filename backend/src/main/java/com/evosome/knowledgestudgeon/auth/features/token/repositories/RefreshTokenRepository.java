package com.evosome.knowledgestudgeon.auth.features.token.repositories;

import com.evosome.knowledgestudgeon.auth.models.RefreshToken;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи token: поиск refresh-токена по SHA-256 хэшу. */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);
}
