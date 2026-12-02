package com.evosome.knowledgestudgeon.sessions.features.complete.services;

import com.evosome.knowledgestudgeon.shared.config.KsProperties;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * points = base(tier): 1->100, 2->200, 3->400; формула версионируется (scoring_version),
 * старые completions не пересчитываются (Scoring & Leaderboard).
 */
@Service
@RequiredArgsConstructor
public class ScoringService {

    private final KsProperties properties;

    public String version() {
        return properties.getSessions().getScoringVersion();
    }

    public long pointsFor(int tier) {
        List<Integer> base = properties.getSessions().getBasePoints();
        return base.get(Math.min(Math.max(tier, 1), base.size()) - 1);
    }

    public long minDurationSeconds(int tier) {
        List<Duration> durations = properties.getSessions().getMinDurations();
        return durations.get(Math.min(Math.max(tier, 1), durations.size()) - 1).toSeconds();
    }
}
