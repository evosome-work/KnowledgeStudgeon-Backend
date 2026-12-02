package com.evosome.knowledgestudgeon.auth.features.register.services;

import com.evosome.knowledgestudgeon.auth.features.register.models.RegisterResponse;
import com.evosome.knowledgestudgeon.auth.features.register.mappers.RegisterMapper;
import com.evosome.knowledgestudgeon.auth.features.register.repositories.RegisterPlayerRepository;
import com.evosome.knowledgestudgeon.auth.features.token.models.TokenPair;
import com.evosome.knowledgestudgeon.auth.features.token.services.TokenIssuerService;
import com.evosome.knowledgestudgeon.auth.models.Player;
import com.evosome.knowledgestudgeon.shared.error.ApiErrorCode;
import com.evosome.knowledgestudgeon.shared.error.ApiException;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * US1: создание аккаунта по уникальному нику + сразу выдача access/refresh.
 * Восстановления нет (ADR-002); idempotency-key нет (ADR-008) — повторный POST может создать дубль-аккаунт
 * с другим ником, занятый ник даст 409 + suggestions.
 */
@Service
@RequiredArgsConstructor
public class AccountRegisterService {

    private final RegisterPlayerRepository playerRepository;
    private final NicknameValidator nicknameValidator;
    private final NicknameSuggester nicknameSuggester;
    private final TokenIssuerService tokenIssuerService;
    private final RegisterMapper registerMapper;

    @Transactional
    public RegisterResponse register(String nickname) {
        nicknameValidator.validate(nickname);

        if (playerRepository.existsByNicknameIgnoreCase(nickname)) {
            throw nicknameTaken(nickname);
        }

        Player player = Player.create(nickname);
        player.setCreatedAt(Instant.now());
        try {
            playerRepository.saveAndFlush(player);
        } catch (DataIntegrityViolationException e) {
            // гонка по unique(lower(nickname))
            throw nicknameTaken(nickname);
        }

        TokenPair pair = tokenIssuerService.issuePair(player, UUID.randomUUID(), Instant.now()).pair();
        return RegisterResponse.of(registerMapper.toPlayerInfo(player), pair);
    }

    private ApiException nicknameTaken(String nickname) {
        return new ApiException(409, ApiErrorCode.NICKNAME_TAKEN, "Nickname is already taken",
                "Nickname '" + nickname + "' is already in use",
                nicknameSuggester.suggest(nickname));
    }
}
