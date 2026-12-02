package com.evosome.knowledgestudgeon.sessions.features.complete;

import com.evosome.knowledgestudgeon.sessions.features.complete.models.CompletionResponse;
import com.evosome.knowledgestudgeon.sessions.features.complete.services.CompleteLevelService;
import com.evosome.knowledgestudgeon.shared.security.CurrentPlayerProvider;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /api/v1/me/sessions/{sessionId}/levels/{nodeId}/completions — завершение уровня (US3).
 * Тело пустое `{}`: время клиента не доверяем, все проверки по часам БД.
 */
@RestController("completeLevelController")
@RequestMapping(value = "/api/v1/me/sessions", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class Controller {

    private final CompleteLevelService completeLevelService;
    private final CurrentPlayerProvider currentPlayerProvider;

    @PostMapping("/{sessionId}/levels/{nodeId}/completions")
    public CompletionResponse complete(@PathVariable UUID sessionId,
                                       @PathVariable UUID nodeId,
                                       @RequestBody(required = false) Map<String, Object> ignoredBody) {
        return completeLevelService.complete(currentPlayerProvider.requirePlayerId(), sessionId, nodeId);
    }
}
