package com.recommendation.scoring.model;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Represents a single recommendation event: a ranked list of items shown to a user.
 * This is the core input to the scoring system — your recommendation algorithm produces
 * these, and the scorer evaluates them against actual user interactions.
 */
public class RecommendationEvent {

    private final String eventId;
    private final String userId;
    private final List<String> recommendedItemIds;
    private final List<String> relevantItemIds;
    private final Instant timestamp;

    /**
     * @param eventId             unique identifier for this recommendation event
     * @param userId              user who received the recommendations
     * @param recommendedItemIds  ordered list of item IDs as ranked by the algorithm (position matters)
     * @param relevantItemIds     ground-truth list of item IDs the user actually found relevant
     *                            (clicked, liked, bookmarked, etc.)
     * @param timestamp           when the recommendation was served
     */
    public RecommendationEvent(String eventId, String userId,
                                List<String> recommendedItemIds,
                                List<String> relevantItemIds,
                                Instant timestamp) {
        this.eventId = Objects.requireNonNull(eventId);
        this.userId = Objects.requireNonNull(userId);
        this.recommendedItemIds = List.copyOf(recommendedItemIds);
        this.relevantItemIds = List.copyOf(relevantItemIds);
        this.timestamp = Objects.requireNonNull(timestamp);
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public List<String> getRecommendedItemIds() {
        return recommendedItemIds;
    }

    public List<String> getRelevantItemIds() {
        return relevantItemIds;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "RecommendationEvent{id='%s', user='%s', recommended=%d, relevant=%d}"
                .formatted(eventId, userId, recommendedItemIds.size(), relevantItemIds.size());
    }
}
