package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Serendipity: measures unexpected but relevant recommendations.
 *
 * An item is serendipitous if:
 *   1. It was NOT expected (not in a baseline/obvious recommendation set), AND
 *   2. The user actually found it relevant (clicked, liked, etc.)
 *
 * Serendipity = |unexpected AND relevant items| / |recommended items|
 *
 * This captures the "pleasant surprise" factor. A perfect serendipity score means
 * every recommendation was something the user didn't expect but ended up liking.
 *
 * The baseline represents what a naive algorithm (e.g., "most popular") would recommend.
 * You provide this baseline to distinguish genuinely smart recommendations from obvious ones.
 */
public class SerendipityCalculator {

    /**
     * @param event             the recommendation event with recommended and relevant item lists
     * @param baselineItemIds   items a naive/obvious algorithm would have recommended
     *                          (e.g., top-N most popular items)
     * @return serendipity score in [0, 1]
     */
    public double calculate(RecommendationEvent event, Set<String> baselineItemIds) {
        List<String> recommended = event.getRecommendedItemIds();
        Set<String> relevant = new HashSet<>(event.getRelevantItemIds());

        if (recommended.isEmpty()) return 0.0;

        long serendipitousCount = recommended.stream()
                .filter(item -> !baselineItemIds.contains(item)) // unexpected
                .filter(relevant::contains)                       // but relevant
                .count();

        return (double) serendipitousCount / recommended.size();
    }

    /**
     * Average serendipity across multiple events.
     */
    public double averageAcrossEvents(List<RecommendationEvent> events,
                                       Set<String> baselineItemIds) {
        return events.stream()
                .mapToDouble(e -> calculate(e, baselineItemIds))
                .average()
                .orElse(0.0);
    }
}
