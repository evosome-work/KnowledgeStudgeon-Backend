package com.evosome.knowledgestudgeon.shared.config;

import java.time.Duration;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** All ks.* settings of player-session-service. */
@Getter
@Setter
@ConfigurationProperties(prefix = "ks")
public class KsProperties {

    private Jwt jwt = new Jwt();
    private Tokens tokens = new Tokens();
    private Sessions sessions = new Sessions();
    private Catalog catalog = new Catalog();
    private Outbox outbox = new Outbox();
    private Cors cors = new Cors();
    private int bodyLimitBytes = 16384;

    @Getter
    @Setter
    public static class Jwt {
        private String privateKeyPath;
        private String publicKeyPath;
        private String keyId;
    }

    @Getter
    @Setter
    public static class Tokens {
        private String issuer = "ks-auth";
        private String audience = "ks-api";
        private Duration accessTtl = Duration.ofMinutes(30);
        private Duration refreshTtl = Duration.ofDays(60);
    }

    @Getter
    @Setter
    public static class Sessions {
        private String scoringVersion = "v1";
        /** points per tier: index 0 -> tier 1. */
        private List<Integer> basePoints = List.of(100, 200, 400);
        /** min duration in AVAILABLE before completion, per tier. */
        private List<Duration> minDurations = List.of(Duration.ofSeconds(5), Duration.ofSeconds(10),
                Duration.ofSeconds(20));
        private Duration completionRateInterval = Duration.ofSeconds(30);
    }

    @Getter
    @Setter
    public static class Catalog {
        private String path = "classpath:catalog/levels.yml";
    }

    @Getter
    @Setter
    public static class Outbox {
        private long pollIntervalMs = 1000L;
        private int batchSize = 50;
        private int maxAttempts = 10;
        private long sendTimeoutMs = 5000L;
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOriginPatterns = List.of("*");
    }
}
