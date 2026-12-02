package com.evosome.knowledgestudgeon.sessions.features.complete.services;

import com.evosome.knowledgestudgeon.sessions.features.complete.models.CompletionResponse;
import com.evosome.knowledgestudgeon.sessions.features.complete.repositories.CompleteNodeRepository;
import com.evosome.knowledgestudgeon.sessions.features.complete.repositories.CompleteNodeStateRepository;
import com.evosome.knowledgestudgeon.sessions.features.complete.repositories.CompleteSessionRepository;
import com.evosome.knowledgestudgeon.sessions.features.complete.repositories.CompletionRepository;
import com.evosome.knowledgestudgeon.sessions.features.outbox.models.EventTypes;
import com.evosome.knowledgestudgeon.sessions.features.outbox.services.SessionOutboxService;
import com.evosome.knowledgestudgeon.sessions.models.GameSession;
import com.evosome.knowledgestudgeon.sessions.models.LevelCompletion;
import com.evosome.knowledgestudgeon.sessions.models.LevelNode;
import com.evosome.knowledgestudgeon.sessions.models.NodeState;
import com.evosome.knowledgestudgeon.sessions.models.NodeStateType;
import com.evosome.knowledgestudgeon.sessions.models.SessionStatus;
import com.evosome.knowledgestudgeon.sessions.services.DbClock;
import com.evosome.knowledgestudgeon.shared.auth.PlayerDTO;
import com.evosome.knowledgestudgeon.shared.auth.PlayerQueryService;
import com.evosome.knowledgestudgeon.shared.config.KsProperties;
import com.evosome.knowledgestudgeon.shared.error.ApiException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * US3 / Game Session.md: проверки в порядке контракта, начисление очков один раз,
 * AND-разблокировка successors, outbox LevelCompleted/SessionCompleted с абсолютными значениями.
 * Время — часы БД (ADR-009); повтор запроса -> 200 с тем же результатом.
 */
@Service
@RequiredArgsConstructor
public class CompleteLevelService {

    private final CompleteSessionRepository sessionRepository;
    private final CompleteNodeRepository nodeRepository;
    private final CompleteNodeStateRepository nodeStateRepository;
    private final CompletionRepository completionRepository;
    private final ScoringService scoringService;
    private final SessionOutboxService outboxService;
    private final PlayerQueryService playerQueryService;
    private final DbClock dbClock;
    private final KsProperties properties;

    @Transactional
    public CompletionResponse complete(UUID playerId, UUID sessionId, UUID nodeId) {
        Instant now = dbClock.now();

        GameSession session = sessionRepository.findById(sessionId)
                .filter(s -> s.getPlayerId().equals(playerId))
                .orElseThrow(ApiException::sessionNotActive);

        LevelCompletion existing = completionRepository.findBySessionIdAndNodeId(sessionId, nodeId).orElse(null);
        if (existing != null) {
            return repeatResponse(session, existing);
        }

        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw ApiException.sessionNotActive();
        }

        LevelNode node = nodeRepository.findBySessionIdAndId(sessionId, nodeId)
                .orElseThrow(ApiException::nodeNotFound);
        NodeState state = nodeStateRepository.findBySessionIdAndNodeId(sessionId, nodeId)
                .orElseThrow(ApiException::nodeNotFound);

        if (state.getState() != NodeStateType.AVAILABLE) {
            throw ApiException.nodeLocked();
        }

        checkRateLimit(playerId, now);
        checkMinDuration(state, node.getTier(), now);

        long points = scoringService.pointsFor(node.getTier());
        boolean firstCompletion = !completionRepository.existsByPlayerIdAndCatalogLevelId(playerId,
                node.getCatalogLevelId());
        completionRepository.save(LevelCompletion.record(sessionId, nodeId, playerId, node, points,
                scoringService.version(), firstCompletion, now));

        state.markPassed(now);
        session.addPoints(points);

        List<UUID> nextUnlocked = unlockSuccessors(sessionId, node, now);

        boolean sessionFinished = isAllPassed(sessionId);
        if (sessionFinished) {
            session.complete(now);
        }
        sessionRepository.save(session);

        long totalScore = completionRepository.sumTotalScore(playerId);
        long levelsPassed = completionRepository.countLevelsPassed(playerId);

        // nickname в payload: leaderboard-service не имеет доступа к БД аккаунтов (ADR-006),
        // player.created не эмитится — событие level.completed самодостаточно.
        PlayerDTO player = playerQueryService.findPlayer(playerId)
                .orElseThrow(() -> ApiException.invalidToken("Player of this token no longer exists"));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sessionId", sessionId.toString());
        payload.put("nodeId", nodeId.toString());
        payload.put("tier", node.getTier());
        payload.put("points", points);
        payload.put("nickname", player.nickname());
        payload.put("totalScore", totalScore);
        payload.put("levelsPassed", levelsPassed);
        outboxService.enqueue(EventTypes.LEVEL_COMPLETED, sessionId, playerId, payload, now);

        if (sessionFinished) {
            outboxService.enqueue(EventTypes.SESSION_COMPLETED, sessionId, playerId, Map.of(
                    "sessionId", sessionId.toString(),
                    "finishedAt", now.toString(),
                    "totalScore", totalScore,
                    "levelsPassed", levelsPassed), now);
        }

        return new CompletionResponse(nodeId, NodeStateType.PASSED.name(), points, session.getScore(),
                totalScore, levelsPassed, session.getStatus().name(), nextUnlocked);
    }

    private CompletionResponse repeatResponse(GameSession session, LevelCompletion completion) {
        return new CompletionResponse(
                completion.getNodeId(),
                NodeStateType.PASSED.name(),
                completion.getPoints(),
                session.getScore(),
                completionRepository.sumTotalScore(completion.getPlayerId()),
                completionRepository.countLevelsPassed(completion.getPlayerId()),
                session.getStatus().name(),
                List.of());
    }

    private void checkRateLimit(UUID playerId, Instant now) {
        Duration interval = properties.getSessions().getCompletionRateInterval();
        completionRepository.findFirstByPlayerIdOrderByCompletedAtDesc(playerId).ifPresent(last -> {
            Duration sinceLast = Duration.between(last.getCompletedAt(), now);
            if (sinceLast.compareTo(interval) < 0) {
                throw ApiException.rateLimited(Math.max(1, interval.minus(sinceLast).getSeconds()));
            }
        });
    }

    private void checkMinDuration(NodeState state, int tier, Instant now) {
        long required = scoringService.minDurationSeconds(tier);
        Instant availableAt = state.getAvailableAt();
        if (availableAt == null || Duration.between(availableAt, now).toSeconds() < required) {
            throw ApiException.levelTooFast(required);
        }
    }

    /** ADR-014: successor открывается, когда пройдены все его предшественники (AND). */
    private List<UUID> unlockSuccessors(UUID sessionId, LevelNode node, Instant now) {
        if (node.getNextIds().isEmpty()) {
            return List.of();
        }
        Map<UUID, List<UUID>> predecessors = new HashMap<>();
        for (LevelNode other : nodeRepository.findBySessionId(sessionId)) {
            for (UUID next : other.getNextIds()) {
                predecessors.computeIfAbsent(next, id -> new ArrayList<>()).add(other.getId());
            }
        }

        Map<UUID, NodeState> states = new HashMap<>();
        nodeStateRepository.findBySessionId(sessionId).forEach(s -> states.put(s.getNodeId(), s));

        List<UUID> unlocked = new ArrayList<>();
        for (UUID successorId : node.getNextIds()) {
            NodeState successor = states.get(successorId);
            if (successor == null || successor.getState() != NodeStateType.LOCKED) {
                continue;
            }
            boolean allPassed = predecessors.getOrDefault(successorId, List.of()).stream()
                    .map(states::get)
                    .allMatch(pred -> pred != null && pred.getState() == NodeStateType.PASSED);
            if (allPassed) {
                successor.markAvailable(now);
                unlocked.add(successorId);
            }
        }
        return unlocked;
    }

    private boolean isAllPassed(UUID sessionId) {
        return nodeStateRepository.findBySessionId(sessionId).stream()
                .allMatch(s -> s.getState() == NodeStateType.PASSED);
    }
}