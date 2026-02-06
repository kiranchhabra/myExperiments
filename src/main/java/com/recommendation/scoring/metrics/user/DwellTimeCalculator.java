package com.recommendation.scoring.metrics.user;

import com.recommendation.scoring.model.InteractionType;
import com.recommendation.scoring.model.UserInteraction;

import java.util.List;

/**
 * Dwell Time metrics: measures how long users spend on recommended content.
 *
 * Longer dwell time generally indicates the content was relevant and engaging.
 * Short dwell time after a click (bounce) suggests the recommendation was misleading.
 *
 * Thresholds are configurable — what counts as "meaningful" dwell depends on content type
 * (a news headline vs. a long-form article have different expectations).
 */
public class DwellTimeCalculator {

    private final long meaningfulDwellThresholdMs;

    public DwellTimeCalculator(long meaningfulDwellThresholdMs) {
        this.meaningfulDwellThresholdMs = meaningfulDwellThresholdMs;
    }

    public DwellTimeCalculator() {
        this(10_000); // default: 10 seconds
    }

    /**
     * Average dwell time across all click interactions.
     */
    public double averageDwellTimeMs(List<UserInteraction> interactions) {
        return interactions.stream()
                .filter(i -> i.getType() == InteractionType.CLICK)
                .filter(i -> i.getDwellTimeMs() > 0)
                .mapToLong(UserInteraction::getDwellTimeMs)
                .average()
                .orElse(0.0);
    }

    /**
     * Bounce rate: fraction of clicks where dwell time is below the meaningful threshold.
     * A bounce means the user clicked but left almost immediately.
     */
    public double bounceRate(List<UserInteraction> interactions) {
        List<UserInteraction> clicks = interactions.stream()
                .filter(i -> i.getType() == InteractionType.CLICK)
                .filter(i -> i.getDwellTimeMs() > 0)
                .toList();

        if (clicks.isEmpty()) {
            return 0.0;
        }

        long bounces = clicks.stream()
                .filter(i -> i.getDwellTimeMs() < meaningfulDwellThresholdMs)
                .count();

        return (double) bounces / clicks.size();
    }

    /**
     * Meaningful read rate: fraction of clicks where the user actually spent time reading.
     * This is the inverse perspective of bounce rate and is more intuitive for reporting.
     */
    public double meaningfulReadRate(List<UserInteraction> interactions) {
        return 1.0 - bounceRate(interactions);
    }

    public long getMeaningfulDwellThresholdMs() {
        return meaningfulDwellThresholdMs;
    }
}
