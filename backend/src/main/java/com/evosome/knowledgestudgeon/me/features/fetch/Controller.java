package com.evosome.knowledgestudgeon.me.features.fetch;

import com.evosome.knowledgestudgeon.me.features.fetch.models.MeResponse;
import com.evosome.knowledgestudgeon.me.features.fetch.services.MeFetchService;
import com.evosome.knowledgestudgeon.shared.security.CurrentPlayerProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/v1/me — профиль и статистика текущего игрока (US4). */
@RestController("meFetchController")
@RequestMapping(value = "/api/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class Controller {

    private final MeFetchService meFetchService;
    private final CurrentPlayerProvider currentPlayerProvider;

    @GetMapping("/me")
    public MeResponse getMe() {
        return meFetchService.getMe(currentPlayerProvider.requirePlayerId());
    }
}
