package com.evosome.knowledgestudgeon.sessions.features.history.mappers;

import com.evosome.knowledgestudgeon.sessions.features.history.models.SessionSummary;
import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HistoryMapper {

    SessionSummary toSummary(GameSession session);
}
