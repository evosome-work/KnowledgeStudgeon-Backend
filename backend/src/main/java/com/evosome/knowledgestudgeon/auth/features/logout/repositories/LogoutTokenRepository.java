package com.evosome.knowledgestudgeon.auth.features.logout.repositories;

import com.evosome.knowledgestudgeon.auth.models.RefreshToken;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий фичи logout: отзыв одного refresh-токена. */
public interface LogoutTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);
}
