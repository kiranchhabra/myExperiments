package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Mean Reciprocal Rank (MRR): how high is the first relevant item in the list?
 *
 * RR = 1 / position_of_first_relevant_item
 * MRR = average RR across all recommendation events
 *
 * If the first relevant item is at position 1, RR = 1.0 (perfect).
 * If it's at position 3, RR = 0.33.
 * If no relevant item is found, RR = 0.0.
 *
 * Use this when the user typically only cares about finding one good item
 * (e.g., "show me something interesting to read right now").
 */
public class MRRCalculator {

    public double reciprocalRank(RecommendationEvent event) {
        List<String> recommended = event.getRecommendedItemIds();
        Set<String> relevant = new HashSet<>(event.getRelevantItemIds());

        for (int i = 0; i < recommended.size(); i++) {
            if (relevant.contains(recommended.get(i))) {
                return 1.0 / (i + 1);
            }
        }
        return 0.0;
    }

    public double calculate(List<RecommendationEvent> events) {
        return events.stream()
                .mapToDouble(this::reciprocalRank)
                .average()
                .orElse(0.0);
    }
}
