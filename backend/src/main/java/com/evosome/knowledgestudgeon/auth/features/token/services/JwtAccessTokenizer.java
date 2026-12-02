package com.evosome.knowledgestudgeon.auth.features.token.services;

import com.evosome.knowledgestudgeon.auth.models.Player;
import com.evosome.knowledgestudgeon.shared.config.JwtKeyPair;
import com.evosome.knowledgestudgeon.shared.config.KsProperties;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Access JWT (RS256, kid в заголовке, ADR-011). Claims: iss=ks-auth, sub=playerId, aud=ks-api,
 * iat, exp, jti, nickname, typ=access. TTL короткий (30 мин), access не отзывается до exp.
 */
@Service
@RequiredArgsConstructor
public class JwtAccessTokenizer {

    private final JwtKeyPair keyPair;
    private final KsProperties properties;

    public String sign(UUID playerId, String nickname, Instant now) {
        KsProperties.Tokens tokens = properties.getTokens();
        Instant expiresAt = now.plus(tokens.getAccessTtl());

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(tokens.getIssuer())
                .subject(playerId.toString())
                .audience(tokens.getAudience())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(expiresAt))
                .jwtID(UUID.randomUUID().toString())
                .claim("nickname", nickname)
                .claim("typ", "access")
                .build();

        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID(keyPair.keyId())
                .type(JOSEObjectType.JWT)
                .build();

        SignedJWT signedJwt = new SignedJWT(header, claims);
        try {
            signedJwt.sign(new RSASSASigner(keyPair.privateKey()));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot sign access token", e);
        }
        return signedJwt.serialize();
    }
}
