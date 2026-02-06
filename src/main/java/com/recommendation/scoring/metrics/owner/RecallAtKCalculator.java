package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Recall@K: of all the items the user would find relevant, how many did we
 * manage to include in the top-K recommendations?
 *
 * Recall@K = |relevant items in top-K| / |total relevant items|
 *
 * High recall means you're not missing relevant content. Low recall means your
 * algorithm is leaving good content undiscovered.
 *
 * Use this when you care about not missing things the user would like.
 */
public class RecallAtKCalculator {

    private final int k;

    public RecallAtKCalculator(int k) {
        if (k <= 0) throw new IllegalArgumentException("k must be positive");
        this.k = k;
    }

    public double calculate(RecommendationEvent event) {
        List<String> recommended = event.getRecommendedItemIds();
        Set<String> relevant = new HashSet<>(event.getRelevantItemIds());

        if (relevant.isEmpty()) return 0.0;

        int limit = Math.min(k, recommended.size());
        long hits = recommended.subList(0, limit).stream()
                .filter(relevant::contains)
                .count();

        return (double) hits / relevant.size();
    }

    public double averageAcrossEvents(List<RecommendationEvent> events) {
        return events.stream()
                .mapToDouble(this::calculate)
                .average()
                .orElse(0.0);
    }

    public int getK() {
        return k;
    }
}
