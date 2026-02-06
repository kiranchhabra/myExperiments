package com.recommendation.scoring.metrics.user;

import com.recommendation.scoring.model.InteractionType;
import com.recommendation.scoring.model.UserInteraction;

import java.util.List;

/**
 * Click-Through Rate (CTR): the ratio of clicks to impressions.
 *
 * CTR = number of clicks / number of impressions
 *
 * A high CTR means users find the recommended titles/thumbnails compelling enough
 * to click. However, CTR alone doesn't measure satisfaction — clickbait inflates CTR.
 * Always pair with dwell time and engagement metrics.
 */
public class ClickThroughRateCalculator {

    public double calculate(List<UserInteraction> interactions) {
        long impressions = interactions.stream()
                .filter(i -> i.getType() == InteractionType.IMPRESSION)
                .count();
        long clicks = interactions.stream()
                .filter(i -> i.getType() == InteractionType.CLICK)
                .count();

        if (impressions == 0) {
            return 0.0;
        }
        return (double) clicks / impressions;
    }

    /**
     * CTR for a specific user.
     */
    public double calculateForUser(List<UserInteraction> interactions, String userId) {
        List<UserInteraction> userInteractions = interactions.stream()
                .filter(i -> i.getUserId().equals(userId))
                .toList();
        return calculate(userInteractions);
    }
}
