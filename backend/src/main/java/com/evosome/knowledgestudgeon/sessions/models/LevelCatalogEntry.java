package com.evosome.knowledgestudgeon.sessions.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Тип уровня в версионированном каталоге (ADR-013): seed из YAML, id строкой вида
 * `core.arithmetic.basics`. Из каталога генерируется roadmap.
 */
@Entity
@Table(name = "level_catalog_entries")
@Getter
@Setter
@NoArgsConstructor
public class LevelCatalogEntry {

    @Id
    @Column(length = 128)
    private String id;

    @Column(name = "type_id", nullable = false, length = 64)
    private String typeId;

    @Column(nullable = false)
    private int tier;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "catalog_version", nullable = false, length = 16)
    private String catalogVersion;

    public static LevelCatalogEntry fromYaml(String id, String typeId, int tier, String title,
                                             boolean active, String catalogVersion) {
        LevelCatalogEntry entry = new LevelCatalogEntry();
        entry.id = id;
        entry.typeId = typeId;
        entry.tier = tier;
        entry.title = title;
        entry.active = active;
        entry.catalogVersion = catalogVersion;
        return entry;
    }
}
