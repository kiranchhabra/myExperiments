package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Normalized Discounted Cumulative Gain (NDCG@K): measures ranking quality.
 *
 * Unlike Precision@K which treats all positions equally, NDCG rewards placing
 * relevant items higher in the list. An item at position 1 contributes more
 * to the score than one at position 5.
 *
 * NDCG = DCG / IDCG where:
 *   DCG  = sum of (relevance_i / log2(i + 1)) for each position i
 *   IDCG = DCG of the ideal (perfect) ranking
 *
 * Score ranges from 0 to 1. A score of 1.0 means the algorithm produced
 * the perfect ranking order.
 *
 * This is the single most informative ranking metric for recommendation systems.
 */
public class NDCGCalculator {

    private final int k;

    public NDCGCalculator(int k) {
        if (k <= 0) throw new IllegalArgumentException("k must be positive");
        this.k = k;
    }

    public double calculate(RecommendationEvent event) {
        List<String> recommended = event.getRecommendedItemIds();
        Set<String> relevant = new HashSet<>(event.getRelevantItemIds());

        if (relevant.isEmpty()) return 0.0;

        int limit = Math.min(k, recommended.size());

        double dcg = computeDCG(recommended, relevant, limit);
        double idcg = computeIdealDCG(relevant.size(), limit);

        if (idcg == 0.0) return 0.0;
        return dcg / idcg;
    }

    private double computeDCG(List<String> ranked, Set<String> relevant, int limit) {
        double dcg = 0.0;
        for (int i = 0; i < limit; i++) {
            if (relevant.contains(ranked.get(i))) {
                // Using binary relevance (1 if relevant, 0 if not)
                dcg += 1.0 / log2(i + 2); // i+2 because positions are 1-indexed and log2(1)=0
            }
        }
        return dcg;
    }

    private double computeIdealDCG(int totalRelevant, int limit) {
        double idcg = 0.0;
        int idealHits = Math.min(totalRelevant, limit);
        for (int i = 0; i < idealHits; i++) {
            idcg += 1.0 / log2(i + 2);
        }
        return idcg;
    }

    private double log2(double x) {
        return Math.log(x) / Math.log(2);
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
