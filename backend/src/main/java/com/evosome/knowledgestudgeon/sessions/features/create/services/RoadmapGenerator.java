package com.evosome.knowledgestudgeon.sessions.features.create.services;

import com.evosome.knowledgestudgeon.sessions.models.LevelCatalogEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * Детерминированная генерация roadmap: tiers + DAG, seed = sessionId (Game Session.md).
 * Узел открывается, когда пройдены все предшественники (ADR-014, AND).
 * Корни — минимальный tier; граф ацикличен по построению (рёбра только tier -> tier+1).
 */
@Service
public class RoadmapGenerator {

    public record NodeDraft(UUID id, String catalogLevelId, int tier, List<UUID> nextIds) {
    }

    public List<NodeDraft> generate(List<LevelCatalogEntry> entries, long seed) {
        Random random = new Random(seed);

        Map<Integer, List<LevelCatalogEntry>> byTier = new TreeMap<>();
        for (LevelCatalogEntry entry : entries) {
            byTier.computeIfAbsent(entry.getTier(), t -> new ArrayList<>()).add(entry);
        }

        Map<String, UUID> nodeIds = new LinkedHashMap<>();
        for (LevelCatalogEntry entry : entries) {
            nodeIds.put(entry.getId(), UUID.randomUUID());
        }

        Map<UUID, List<UUID>> edges = new LinkedHashMap<>();
        List<List<LevelCatalogEntry>> tierGroups = new ArrayList<>(byTier.values());
        for (int t = 0; t + 1 < tierGroups.size(); t++) {
            List<UUID> from = shuffledIds(tierGroups.get(t), nodeIds, random);
            List<UUID> to = shuffledIds(tierGroups.get(t + 1), nodeIds, random);

            // каждый узел tier -> минимум один преемник в следующем tier
            for (int i = 0; i < from.size(); i++) {
                List<UUID> next = edges.computeIfAbsent(from.get(i), id -> new ArrayList<>());
                addEdge(next, to.get(i % to.size()));
                if (to.size() > 1 && random.nextBoolean()) {
                    addEdge(next, to.get((i + 1 + random.nextInt(to.size() - 1)) % to.size()));
                }
            }
            // покрытие: у каждого узла следующего tier есть предшественник
            List<UUID> incoming = new ArrayList<>();
            edges.forEach((source, targets) -> incoming.addAll(targets));
            for (int j = 0; j < to.size(); j++) {
                if (!incoming.contains(to.get(j))) {
                    addEdge(edges.computeIfAbsent(from.get(j % from.size()), id -> new ArrayList<>()), to.get(j));
                }
            }
        }

        List<NodeDraft> drafts = new ArrayList<>();
        for (LevelCatalogEntry entry : entries) {
            UUID id = nodeIds.get(entry.getId());
            drafts.add(new NodeDraft(id, entry.getId(), entry.getTier(),
                    edges.getOrDefault(id, List.of())));
        }
        return drafts;
    }

    private List<UUID> shuffledIds(List<LevelCatalogEntry> entries, Map<String, UUID> nodeIds, Random random) {
        List<UUID> ids = entries.stream().map(entry -> nodeIds.get(entry.getId())).toList();
        List<UUID> copy = new ArrayList<>(ids);
        java.util.Collections.shuffle(copy, random);
        return copy;
    }

    private void addEdge(List<UUID> edges, UUID target) {
        if (!edges.contains(target)) {
            edges.add(target);
        }
    }

    /** node id -> список предшественников (для AND-разблокировки). */
    public static Map<UUID, List<UUID>> predecessors(List<NodeDraft> drafts) {
        Map<UUID, List<UUID>> predecessors = new HashMap<>();
        for (NodeDraft draft : drafts) {
            for (UUID next : draft.nextIds()) {
                predecessors.computeIfAbsent(next, id -> new ArrayList<>()).add(draft.id());
            }
        }
        return predecessors;
    }
}
