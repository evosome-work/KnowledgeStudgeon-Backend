package com.evosome.knowledgestudgeon.sessions.features.catalog.services;

import com.evosome.knowledgestudgeon.sessions.features.catalog.repositories.LevelCatalogRepository;
import com.evosome.knowledgestudgeon.sessions.models.LevelCatalogEntry;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Текущая версия каталога и его активные уровни. */
@Service
@RequiredArgsConstructor
public class CatalogService {

    private final LevelCatalogRepository catalogRepository;

    private volatile String currentVersion;

    void activateVersion(String version) {
        this.currentVersion = version;
    }

    public String requireVersion() {
        String version = currentVersion;
        if (version == null) {
            throw new IllegalStateException("Level catalog is not seeded yet");
        }
        return version;
    }

    public List<LevelCatalogEntry> activeLevels() {
        List<LevelCatalogEntry> levels =
                catalogRepository.findByActiveTrueAndCatalogVersionOrderByTierAscIdAsc(requireVersion());
        if (levels.isEmpty()) {
            throw new IllegalStateException("Level catalog version " + requireVersion() + " has no active levels");
        }
        return levels;
    }
}
