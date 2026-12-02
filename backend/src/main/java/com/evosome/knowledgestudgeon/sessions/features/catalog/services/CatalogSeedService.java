package com.evosome.knowledgestudgeon.sessions.features.catalog.services;

import com.evosome.knowledgestudgeon.sessions.features.catalog.repositories.LevelCatalogRepository;
import com.evosome.knowledgestudgeon.sessions.models.LevelCatalogEntry;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.yaml.snakeyaml.Yaml;

/**
 * ADR-013: каталог уровней — версионированный YAML в репозитории, идемпотентный seed при старте.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogSeedService {

    private final LevelCatalogRepository catalogRepository;
    private final CatalogService catalogService;
    private final org.springframework.core.io.ResourceLoader resourceLoader;
    private final com.evosome.knowledgestudgeon.shared.config.KsProperties properties;

    public void seed() {
        var resource = resourceLoader.getResource(properties.getCatalog().getPath());
        try (InputStream in = resource.getInputStream()) {
            Map<String, Object> root = new Yaml().load(in);
            String version = String.valueOf(root.get("version"));
            List<Map<String, Object>> levels = castLevels(root.get("levels"));

            catalogRepository.saveAll(levels.stream()
                    .filter(level -> !Boolean.FALSE.equals(level.get("active")))
                    .map(level -> LevelCatalogEntry.fromYaml(
                            String.valueOf(level.get("id")),
                            String.valueOf(level.getOrDefault("typeId", "quiz")),
                            asInt(level.get("tier")),
                            String.valueOf(level.get("title")),
                            !Boolean.FALSE.equals(level.get("active")),
                            version))
                    .filter(entry -> !catalogRepository.existsById(entry.getId()))
                    .toList());

            catalogService.activateVersion(version);
            log.info("Level catalog seeded: version={}, entries={}", version, levels.size());
        } catch (Exception e) {
            throw new IllegalStateException("Cannot seed level catalog from " + resource, e);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> castLevels(Object value) {
        return value instanceof List<?> list ? (List<Map<String, Object>>) list : List.of();
    }

    private static int asInt(Object value) {
        return value instanceof Number number ? number.intValue() : Integer.parseInt(String.valueOf(value));
    }
}
