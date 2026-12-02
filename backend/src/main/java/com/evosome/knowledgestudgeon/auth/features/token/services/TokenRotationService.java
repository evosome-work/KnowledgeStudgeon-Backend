package com.evosome.knowledgestudgeon.auth.features.token.services;

import com.evosome.knowledgestudgeon.auth.features.token.models.TokenPair;
import com.evosome.knowledgestudgeon.auth.features.token.repositories.RefreshTokenRepository;
import com.evosome.knowledgestudgeon.auth.models.RefreshToken;
import com.evosome.knowledgestudgeon.shared.error.ApiException;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Rotation: старый refresh отзывается (revokedAt, replacedBy), новый получает тот же familyId.
 * Reuse detection в MVP выключен (Auth.md); несколько активных refresh на игрока разрешено.
 */
@Service
@RequiredArgsConstructor
public class TokenRotationService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenIssuerService tokenIssuerService;

    @Transactional
    public TokenPair rotate(String rawRefreshToken) {
        String hash = TokenIssuerService.sha256Hex(rawRefreshToken);
        RefreshToken current = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(ApiException::invalidGrant);

        Instant now = Instant.now();
        if (!current.isActiveAt(now)) {
            throw ApiException.invalidGrant();
        }

        TokenIssuerService.IssuedPair issued =
                tokenIssuerService.issuePair(current.getPlayer(), current.getFamilyId(), now);
        current.revoke(now, issued.refreshToken().getId());
        return issued.pair();
    }
}
