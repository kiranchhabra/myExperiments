package com.recommendation.scoring.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Records a single user interaction with a recommended content item.
 */
public class UserInteraction {

    private final String userId;
    private final String itemId;
    private final InteractionType type;
    private final Instant timestamp;
    private final long dwellTimeMs;

    public UserInteraction(String userId, String itemId, InteractionType type,
                           Instant timestamp, long dwellTimeMs) {
        this.userId = Objects.requireNonNull(userId);
        this.itemId = Objects.requireNonNull(itemId);
        this.type = Objects.requireNonNull(type);
        this.timestamp = Objects.requireNonNull(timestamp);
        this.dwellTimeMs = dwellTimeMs;
    }

    public UserInteraction(String userId, String itemId, InteractionType type, Instant timestamp) {
        this(userId, itemId, type, timestamp, 0);
    }

    public String getUserId() {
        return userId;
    }

    public String getItemId() {
        return itemId;
    }

    public InteractionType getType() {
        return type;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public long getDwellTimeMs() {
        return dwellTimeMs;
    }

    @Override
    public String toString() {
        return "UserInteraction{user='%s', item='%s', type=%s, dwellMs=%d}"
                .formatted(userId, itemId, type, dwellTimeMs);
    }
}
