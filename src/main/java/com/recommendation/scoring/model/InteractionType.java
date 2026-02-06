package com.recommendation.scoring.model;

/**
 * Types of user interactions with recommended content.
 */
public enum InteractionType {
    IMPRESSION,
    CLICK,
    LIKE,
    SHARE,
    COMMENT,
    BOOKMARK,
    SKIP,
    DISMISS
}
