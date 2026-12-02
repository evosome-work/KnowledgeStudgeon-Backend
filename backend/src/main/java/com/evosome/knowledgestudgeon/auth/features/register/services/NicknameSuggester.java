package com.evosome.knowledgestudgeon.auth.features.register.services;

import com.evosome.knowledgestudgeon.auth.features.register.repositories.RegisterPlayerRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 3–5 свободных вариантов ника при 409 NICKNAME_TAKEN (US1). */
@Service
@RequiredArgsConstructor
public class NicknameSuggester {

    private static final int MAX_LENGTH = 20;

    private final RegisterPlayerRepository playerRepository;

    public List<String> suggest(String takenNickname) {
        String base = takenNickname.length() > MAX_LENGTH - 4
                ? takenNickname.substring(0, MAX_LENGTH - 4)
                : takenNickname;
        List<String> candidates = new ArrayList<>();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < 40 && candidates.size() < 5; i++) {
            String suffix = random.nextInt(2) == 0
                    ? "_" + random.nextInt(10, 100)
                    : "_" + randomletter(random) + randomletter(random);
            String candidate = base + suffix;
            if (candidate.length() <= MAX_LENGTH
                    && !candidate.equalsIgnoreCase(takenNickname)
                    && !candidates.contains(candidate)
                    && !playerRepository.existsByNicknameIgnoreCase(candidate)) {
                candidates.add(candidate);
            }
        }
        return candidates;
    }

    private String randomletter(ThreadLocalRandom random) {
        return String.valueOf((char) ('a' + random.nextInt('z' - 'a' + 1)));
    }
}
