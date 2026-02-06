package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.ContentItem;

import java.util.List;
import java.util.Map;

/**
 * Novelty: measures whether recommendations surface non-obvious, less popular items.
 *
 * Novelty is the inverse of popularity. Recommending "the most popular article today"
 * requires zero intelligence — any algorithm can do that. The value of a recommendation
 * system is surfacing items the user wouldn't have found on their own.
 *
 * Self-information novelty: -log2(popularity) for each item.
 * More popular items have lower novelty scores.
 *
 * As an owner, moderate novelty is good — it means your algorithm is discovering
 * content beyond the obvious hits. Very high novelty could mean obscure/irrelevant content.
 */
public class NoveltyCalculator {

    /**
     * Average self-information novelty of recommended items.
     * Uses item popularity scores where higher = more popular.
     *
     * @param recommendedItems items with popularityScore in range (0, 1]
     * @return average novelty score (higher = more novel/less obvious)
     */
    public double averageNovelty(List<ContentItem> recommendedItems) {
        if (recommendedItems.isEmpty()) return 0.0;

        return recommendedItems.stream()
                .mapToDouble(item -> selfInformation(item.getPopularityScore()))
                .average()
                .orElse(0.0);
    }

    /**
     * Novelty using interaction counts as a proxy for popularity.
     *
     * @param recommendedItemIds  the recommended item IDs
     * @param itemInteractionCounts  map of itemId -> number of total interactions
     * @param totalUsers  total number of users in the system
     */
    public double averageNoveltyFromCounts(List<String> recommendedItemIds,
                                            Map<String, Long> itemInteractionCounts,
                                            long totalUsers) {
        if (recommendedItemIds.isEmpty() || totalUsers <= 0) return 0.0;

        return recommendedItemIds.stream()
                .mapToDouble(itemId -> {
                    long count = itemInteractionCounts.getOrDefault(itemId, 0L);
                    double popularity = (double) count / totalUsers;
                    return selfInformation(Math.max(popularity, 1e-10));
                })
                .average()
                .orElse(0.0);
    }

    /**
     * Self-information: -log2(popularity). Higher value = more surprising/novel.
     */
    private double selfInformation(double popularity) {
        if (popularity <= 0 || popularity > 1.0) {
            return 0.0;
        }
        return -Math.log(popularity) / Math.log(2);
    }
}
