package com.evosome.knowledgestudgeon.sessions.features.create;

import com.evosome.knowledgestudgeon.sessions.features.create.models.SessionResponse;
import com.evosome.knowledgestudgeon.sessions.features.create.services.CreateSessionService;
import com.evosome.knowledgestudgeon.shared.security.CurrentPlayerProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/v1/me/sessions — новая сессия; старая ACTIVE -> ABANDONED (US2). */
@RestController("createSessionController")
@RequestMapping(value = "/api/v1/me/sessions", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class Controller {

    private final CreateSessionService createSessionService;
    private final CurrentPlayerProvider currentPlayerProvider;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse createSession() {
        return createSessionService.create(currentPlayerProvider.requirePlayerId());
    }
}
