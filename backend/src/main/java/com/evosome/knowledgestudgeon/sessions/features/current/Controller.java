package com.evosome.knowledgestudgeon.sessions.features.current;

import com.evosome.knowledgestudgeon.sessions.features.create.models.SessionResponse;
import com.evosome.knowledgestudgeon.sessions.features.current.services.CurrentSessionService;
import com.evosome.knowledgestudgeon.shared.security.CurrentPlayerProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/v1/me/sessions/current — текущая ACTIVE-сессия с roadmap. */
@RestController("currentSessionController")
@RequestMapping(value = "/api/v1/me/sessions", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class Controller {

    private final CurrentSessionService currentSessionService;
    private final CurrentPlayerProvider currentPlayerProvider;

    @GetMapping("/current")
    public SessionResponse getCurrent() {
        return currentSessionService.getCurrent(currentPlayerProvider.requirePlayerId());
    }
}
