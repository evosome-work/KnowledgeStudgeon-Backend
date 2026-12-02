package com.evosome.knowledgestudgeon.auth.features.register.mappers;

import com.evosome.knowledgestudgeon.auth.features.register.models.PlayerInfo;
import com.evosome.knowledgestudgeon.auth.models.Player;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RegisterMapper {

    PlayerInfo toPlayerInfo(Player player);
}
