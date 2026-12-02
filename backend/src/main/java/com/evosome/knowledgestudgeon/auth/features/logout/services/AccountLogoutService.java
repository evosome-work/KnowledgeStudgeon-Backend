package com.evosome.knowledgestudgeon.auth.features.logout.services;

import com.evosome.knowledgestudgeon.auth.features.logout.repositories.LogoutTokenRepository;
import com.evosome.knowledgestudgeon.auth.features.token.services.TokenIssuerService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * US6: отзывает только переданный refresh — другие устройства (другие токены) не затрагиваются.
 * Повторный logout идемпотентен: всегда 204, даже если токен неизвестен.
 */
@Service
@RequiredArgsConstructor
public class AccountLogoutService {

    private final LogoutTokenRepository logoutTokenRepository;

    @Transactional
    public void logout(String rawRefreshToken) {
        String hash = TokenIssuerService.sha256Hex(rawRefreshToken);
        logoutTokenRepository.findByTokenHash(hash)
                .filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> token.revoke(Instant.now(), null));
    }
}
