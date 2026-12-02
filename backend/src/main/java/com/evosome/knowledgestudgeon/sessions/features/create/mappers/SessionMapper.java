package com.evosome.knowledgestudgeon.sessions.features.create.mappers;

import com.evosome.knowledgestudgeon.sessions.features.create.models.SessionResponse;
import com.evosome.knowledgestudgeon.sessions.features.create.models.SessionResponse.NodeStateView;
import com.evosome.knowledgestudgeon.sessions.features.create.models.SessionResponse.Roadmap;
import com.evosome.knowledgestudgeon.sessions.features.create.models.SessionResponse.RoadmapNode;
import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import com.evosome.knowledgestudgeon.sessions.models.LevelNode;
import com.evosome.knowledgestudgeon.sessions.models.NodeState;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * SessionResponse = GameSession + roadmap-снапшот + состояния узлов.
 * Маппится один раз при генерации и переиспользуется current-фичей.
 */
@Mapper(componentModel = "spring")
public interface SessionMapper {

    default SessionResponse toResponse(GameSession session,
                                       List<LevelNode> nodes,
                                       List<NodeState> states) {
        Map<UUID, NodeStateView> stateViews = states.stream()
                .collect(Collectors.toMap(NodeState::getNodeId, this::toStateView));
        return new SessionResponse(
                session.getId(),
                session.getStatus(),
                session.getStartedAt(),
                session.getFinishedAt(),
                session.getAbandonedAt(),
                session.getScore(),
                new Roadmap(session.getCatalogVersion(), nodes.stream().map(this::toRoadmapNode).toList()),
                stateViews);
    }

    @Mapping(target = "next", source = "nextIds")
    RoadmapNode toRoadmapNode(LevelNode node);

    NodeStateView toStateView(NodeState state);
}
