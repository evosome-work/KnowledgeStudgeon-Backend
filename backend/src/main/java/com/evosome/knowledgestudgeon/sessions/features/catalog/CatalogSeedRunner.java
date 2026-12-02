package com.evosome.knowledgestudgeon.sessions.features.catalog;

import com.evosome.knowledgestudgeon.sessions.features.catalog.services.CatalogSeedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Seed каталога уровней из YAML при старте (Docker Compose note: seed при старте). */
@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogSeedRunner {

    private final CatalogSeedService catalogSeedService;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        catalogSeedService.seed();
    }
}
