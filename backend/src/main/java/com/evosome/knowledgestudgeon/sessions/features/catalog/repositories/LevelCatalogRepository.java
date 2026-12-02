package com.evosome.knowledgestudgeon.sessions.features.catalog.repositories;

import com.evosome.knowledgestudgeon.sessions.models.LevelCatalogEntry;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий каталога: загрузка активных уровней текущей версии. */
public interface LevelCatalogRepository extends JpaRepository<LevelCatalogEntry, String> {

    List<LevelCatalogEntry> findByActiveTrueAndCatalogVersionOrderByTierAscIdAsc(String catalogVersion);
}
