package com.evosome.knowledgestudgeon.me.features.fetch.mappers;

import com.evosome.knowledgestudgeon.me.features.fetch.models.MeResponse;
import com.evosome.knowledgestudgeon.shared.auth.PlayerDTO;
import com.evosome.knowledgestudgeon.shared.sessions.PlayerStatsDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MeMapper {

    @Mapping(target = "id", source = "player.id")
    @Mapping(target = "nickname", source = "player.nickname")
    @Mapping(target = "createdAt", source = "player.createdAt")
    @Mapping(target = "totalScore", source = "stats.totalScore")
    @Mapping(target = "levelsPassed", source = "stats.levelsPassed")
    MeResponse toResponse(PlayerDTO player, PlayerStatsDTO stats);
}
