package com.evosome.knowledgestudgeon.shared.config;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

/** Loaded RSA material for access-token signing/verification (ADR-011: RS256). */
public record JwtKeyPair(RSAPrivateKey privateKey, RSAPublicKey publicKey, String keyId) {
}
