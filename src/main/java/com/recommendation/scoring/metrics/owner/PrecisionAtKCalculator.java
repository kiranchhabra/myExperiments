package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Precision@K: of the top-K items recommended, how many were actually relevant?
 *
 * Precision@K = |relevant items in top-K| / K
 *
 * This tells you how "accurate" your top recommendations are. A precision@5 of 0.8
 * means 4 out of your top 5 recommendations were things the user actually wanted.
 *
 * Use this when you care about not wasting the user's attention with irrelevant items.
 */
public class PrecisionAtKCalculator {

    private final int k;

    public PrecisionAtKCalculator(int k) {
        if (k <= 0) throw new IllegalArgumentException("k must be positive");
        this.k = k;
    }

    public double calculate(RecommendationEvent event) {
        List<String> recommended = event.getRecommendedItemIds();
        Set<String> relevant = new HashSet<>(event.getRelevantItemIds());

        int limit = Math.min(k, recommended.size());
        if (limit == 0) return 0.0;

        long hits = recommended.subList(0, limit).stream()
                .filter(relevant::contains)
                .count();

        return (double) hits / k;
    }

    /**
     * Average Precision@K across multiple recommendation events.
     */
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
