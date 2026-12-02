package com.evosome.knowledgestudgeon.sessions.features.history;

import com.evosome.knowledgestudgeon.sessions.features.history.models.SessionSummary;
import com.evosome.knowledgestudgeon.sessions.features.history.services.SessionHistoryService;
import com.evosome.knowledgestudgeon.shared.security.CurrentPlayerProvider;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/v1/me/sessions — история сессий игрока. */
@RestController("sessionHistoryController")
@RequestMapping(value = "/api/v1/me/sessions", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class Controller {

    private final SessionHistoryService sessionHistoryService;
    private final CurrentPlayerProvider currentPlayerProvider;

    @GetMapping
    public List<SessionSummary> list() {
        return sessionHistoryService.list(currentPlayerProvider.requirePlayerId());
    }
}
