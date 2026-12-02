package com.evosome.knowledgestudgeon.auth.adapters.repositories;

import com.evosome.knowledgestudgeon.auth.models.Player;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/** Узкий репозиторий адаптера: только загрузка игрока по id. */
public interface PlayerLookupRepository extends JpaRepository<Player, UUID> {
}
