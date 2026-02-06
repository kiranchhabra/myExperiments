package com.recommendation.scoring.metrics.user;

import com.recommendation.scoring.model.InteractionType;
import com.recommendation.scoring.model.UserInteraction;

import java.util.List;
import java.util.Map;

/**
 * Engagement Score: a weighted composite of different interaction types.
 *
 * Different interactions signal different levels of engagement:
 * - A "like" is lightweight engagement
 * - A "share" is strong engagement (user vouches for it publicly)
 * - A "comment" is deep engagement
 * - A "bookmark" signals intent to return
 *
 * The score is normalized per impression so it stays comparable across different
 * recommendation sets of different sizes.
 */
public class EngagementScoreCalculator {

    private final Map<InteractionType, Double> weights;

    public EngagementScoreCalculator(Map<InteractionType, Double> weights) {
        this.weights = Map.copyOf(weights);
    }

    /**
     * Default weights reflecting typical engagement value hierarchy.
     */
    public EngagementScoreCalculator() {
        this(Map.of(
                InteractionType.CLICK, 1.0,
                InteractionType.LIKE, 2.0,
                InteractionType.BOOKMARK, 3.0,
                InteractionType.COMMENT, 4.0,
                InteractionType.SHARE, 5.0,
                InteractionType.DISMISS, -2.0
        ));
    }

    /**
     * Total weighted engagement score for a set of interactions.
     */
    public double totalScore(List<UserInteraction> interactions) {
        return interactions.stream()
                .mapToDouble(i -> weights.getOrDefault(i.getType(), 0.0))
                .sum();
    }

    /**
     * Engagement score normalized by number of impressions.
     * This makes scores comparable across recommendation sets of different sizes.
     */
    public double scorePerImpression(List<UserInteraction> interactions) {
        long impressions = interactions.stream()
                .filter(i -> i.getType() == InteractionType.IMPRESSION)
                .count();

        if (impressions == 0) {
            return 0.0;
        }

        return totalScore(interactions) / impressions;
    }

    /**
     * Skip rate: fraction of impressions that were explicitly skipped or had no interaction.
     */
    public double skipRate(List<UserInteraction> interactions) {
        long impressions = interactions.stream()
                .filter(i -> i.getType() == InteractionType.IMPRESSION)
                .count();
        long skips = interactions.stream()
                .filter(i -> i.getType() == InteractionType.SKIP)
                .count();

        if (impressions == 0) {
            return 0.0;
        }
        return (double) skips / impressions;
    }

    public Map<InteractionType, Double> getWeights() {
        return weights;
    }
}
