package com.evosome.knowledgestudgeon.shared.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Loads the RSA pair from PEM files. If the files are missing (first run), a fresh
 * RSA-2048 pair is generated and persisted to the configured paths, so the service
 * boots out of the box and tokens survive restarts. Rotate manually by deleting the files
 * (or regenerate explicitly: java backend/tools/Keygen.java keys).
 */
@Slf4j
@Configuration
public class JwtKeyConfig {

    @Bean
    public JwtKeyPair jwtKeyPair(KsProperties properties) {
        KsProperties.Jwt jwt = properties.getJwt();
        Path privatePath = Path.of(jwt.getPrivateKeyPath());
        Path publicPath = Path.of(jwt.getPublicKeyPath());
        if (Files.notExists(privatePath) || Files.notExists(publicPath)) {
            log.warn("JWT key pair not found ({} / {}) - generating a new RSA-2048 pair", privatePath, publicPath);
            generateKeyPair(privatePath, publicPath);
        }
        RSAPrivateKey privateKey = readPrivateKey(privatePath);
        RSAPublicKey publicKey = readPublicKey(publicPath);
        log.info("JWT keys loaded: private={}, public={}, kid={}",
                privatePath, publicPath, jwt.getKeyId());
        return new JwtKeyPair(privateKey, publicKey, jwt.getKeyId());
    }

    private void generateKeyPair(Path privatePath, Path publicPath) {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair pair = generator.generateKeyPair();
            writePem(privatePath, "PRIVATE KEY", pair.getPrivate().getEncoded());
            writePem(publicPath, "PUBLIC KEY", pair.getPublic().getEncoded());
            log.info("JWT key pair persisted to {} and {}", privatePath.toAbsolutePath(),
                    publicPath.toAbsolutePath());
        } catch (Exception e) {
            throw new IllegalStateException("Cannot generate JWT key pair into "
                    + privatePath.toAbsolutePath() + " (is the location writable?)", e);
        }
    }

    private void writePem(Path file, String label, byte[] der) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        String body = Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(der);
        Files.writeString(file, "-----BEGIN " + label + "-----\n" + body + "\n-----END " + label + "-----\n");
    }

    private RSAPrivateKey readPrivateKey(Path file) {
        try {
            byte[] der = readPemDer(file, "PRIVATE KEY");
            return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load RSA private key from " + file.toAbsolutePath()
                    + ". Generate keys with: java backend/tools/Keygen.java keys", e);
        }
    }

    private RSAPublicKey readPublicKey(Path file) {
        try {
            byte[] der = readPemDer(file, "PUBLIC KEY");
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load RSA public key from " + file.toAbsolutePath()
                    + ". Generate keys with: java backend/tools/Keygen.java keys", e);
        }
    }

    private byte[] readPemDer(Path file, String label) throws IOException {
        String content = Files.readAllLines(file).stream().collect(Collectors.joining("\n"));
        String base64 = content
                .replace("-----BEGIN " + label + "-----", "")
                .replace("-----END " + label + "-----", "")
                .replaceAll("\\s", "");
        return Base64.getMimeDecoder().decode(base64);
    }
}
