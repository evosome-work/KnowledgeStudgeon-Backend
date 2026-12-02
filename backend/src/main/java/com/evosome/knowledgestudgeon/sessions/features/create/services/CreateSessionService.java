package com.evosome.knowledgestudgeon.sessions.features.create.services;

import com.evosome.knowledgestudgeon.sessions.features.catalog.services.CatalogService;
import com.evosome.knowledgestudgeon.sessions.features.create.mappers.SessionMapper;
import com.evosome.knowledgestudgeon.sessions.features.create.models.SessionResponse;
import com.evosome.knowledgestudgeon.sessions.features.create.repositories.CreateNodeRepository;
import com.evosome.knowledgestudgeon.sessions.features.create.repositories.CreateNodeStateRepository;
import com.evosome.knowledgestudgeon.sessions.features.create.repositories.CreateSessionRepository;
import com.evosome.knowledgestudgeon.sessions.features.outbox.models.EventTypes;
import com.evosome.knowledgestudgeon.sessions.features.outbox.services.SessionOutboxService;
import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import com.evosome.knowledgestudgeon.sessions.models.LevelNode;
import com.evosome.knowledgestudgeon.sessions.models.NodeState;
import com.evosome.knowledgestudgeon.sessions.models.SessionStatus;
import com.evosome.knowledgestudgeon.sessions.services.DbClock;
import com.evosome.knowledgestudgeon.shared.auth.PlayerDTO;
import com.evosome.knowledgestudgeon.shared.auth.PlayerQueryService;
import com.evosome.knowledgestudgeon.shared.config.KsProperties;
import com.evosome.knowledgestudgeon.shared.error.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * US2 / Game Session.md: POST /me/sessions в одной транзакции —
 * старая ACTIVE -> ABANDONED, новая ACTIVE, roadmap-снапшот, outbox-события.
 * Защиты от дублей на уровне API нет (ADR-008).
 */
@Service
@RequiredArgsConstructor
public class CreateSessionService {

    private final CreateSessionRepository sessionRepository;
    private final CreateNodeRepository nodeRepository;
    private final CreateNodeStateRepository nodeStateRepository;
    private final CatalogService catalogService;
    private final RoadmapGenerator roadmapGenerator;
    private final SessionMapper sessionMapper;
    private final SessionOutboxService outboxService;
    private final PlayerQueryService playerQueryService;
    private final DbClock dbClock;
    private final KsProperties properties;

    @Transactional
    public SessionResponse create(UUID playerId) {
        PlayerDTO player = playerQueryService.findPlayer(playerId)
                .orElseThrow(() -> ApiException.invalidToken("Player of this token no longer exists"));

        Instant now = dbClock.now();

        sessionRepository.findFirstByPlayerIdAndStatus(player.id(), SessionStatus.ACTIVE)
                .ifPresent(previous -> abandon(previous, now));

        GameSession session = GameSession.start(
                player.id(),
                properties.getSessions().getScoringVersion(),
                catalogService.requireVersion(),
                now);
        sessionRepository.save(session);

        var drafts = roadmapGenerator.generate(catalogService.activeLevels(), session.getSeed());
        List<UUID> roots = drafts.stream()
                .map(RoadmapGenerator.NodeDraft::id)
                .filter(id -> drafts.stream().noneMatch(d -> d.nextIds().contains(id)))
                .toList();

        List<LevelNode> nodes = drafts.stream()
                .map(draft -> LevelNode.of(draft.id(), session.getId(), draft.catalogLevelId(),
                        draft.tier(), draft.nextIds()))
                .toList();
        nodeRepository.saveAll(nodes);

        List<NodeState> states = nodes.stream()
                .map(node -> roots.contains(node.getId())
                        ? NodeState.available(session.getId(), node.getId(), now)
                        : NodeState.locked(session.getId(), node.getId()))
                .toList();
        nodeStateRepository.saveAll(states);

        outboxService.enqueue(EventTypes.SESSION_STARTED, session.getId(), player.id(), Map.of(
                "sessionId", session.getId().toString(),
                "catalogVersion", session.getCatalogVersion(),
                "startedAt", now.toString()), now);

        return sessionMapper.toResponse(session, nodes, states);
    }

    private void abandon(GameSession previous, Instant now) {
        previous.abandon(now);
        sessionRepository.save(previous);
        outboxService.enqueue(EventTypes.SESSION_ABANDONED, previous.getId(), previous.getPlayerId(), Map.of(
                "sessionId", previous.getId().toString(),
                "abandonedAt", now.toString(),
                "score", previous.getScore()), now);
    }
}
