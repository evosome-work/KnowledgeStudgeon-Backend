package com.evosome.knowledgestudgeon.auth.features.token.services;

import com.evosome.knowledgestudgeon.auth.features.token.models.TokenPair;
import com.evosome.knowledgestudgeon.auth.features.token.repositories.RefreshTokenRepository;
import com.evosome.knowledgestudgeon.auth.models.Player;
import com.evosome.knowledgestudgeon.auth.models.RefreshToken;
import com.evosome.knowledgestudgeon.shared.config.KsProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Выпуск пары access+refresh. Refresh — opaque `rt_<base64url 32 байт>`, в БД только SHA-256.
 * Возвращает и клиентскую пару, и сохранённую сущность (нужно для replacedBy при ротации).
 */
@Service
@RequiredArgsConstructor
public class TokenIssuerService {

    private final JwtAccessTokenizer accessTokenizer;
    private final RefreshTokenRepository refreshTokenRepository;
    private final KsProperties properties;

    public record IssuedPair(TokenPair pair, RefreshToken refreshToken) {
    }

    public IssuedPair issuePair(Player player, UUID familyId, Instant now) {
        String rawRefresh = newRawRefreshToken();
        RefreshToken entity = RefreshToken.issue(
                player,
                sha256Hex(rawRefresh),
                familyId,
                now,
                now.plus(properties.getTokens().getRefreshTtl()));
        refreshTokenRepository.save(entity);

        String access = accessTokenizer.sign(player.getId(), player.getNickname(), now);
        long accessTtlSeconds = properties.getTokens().getAccessTtl().toSeconds();
        return new IssuedPair(TokenPair.of(access, rawRefresh, accessTtlSeconds), entity);
    }

    public static String newRawRefreshToken() {
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        return "rt_" + Base64.getUrlEncoder().withoutPadding().encodeToString(random);
    }

    public static String sha256Hex(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
