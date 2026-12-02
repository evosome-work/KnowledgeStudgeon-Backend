package com.evosome.knowledgestudgeon.auth.features.register.repositories;

import com.evosome.knowledgestudgeon.auth.models.Player;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Узкий репозиторий фичи register: проверка уникальности ника без учёта регистра. */
public interface RegisterPlayerRepository extends JpaRepository<Player, UUID> {

    @Query("select case when count(p) > 0 then true else false end from Player p "
            + "where lower(p.nickname) = lower(:nickname)")
    boolean existsByNicknameIgnoreCase(@Param("nickname") String nickname);
}
