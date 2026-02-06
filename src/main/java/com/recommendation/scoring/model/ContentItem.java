package com.recommendation.scoring.model;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a piece of content (article, news item) in the catalog.
 */
public class ContentItem {

    private final String itemId;
    private final String category;
    private final Set<String> tags;
    private final Instant publishedAt;
    private final double popularityScore;

    public ContentItem(String itemId, String category, Set<String> tags,
                       Instant publishedAt, double popularityScore) {
        this.itemId = Objects.requireNonNull(itemId);
        this.category = category;
        this.tags = tags != null ? Set.copyOf(tags) : Set.of();
        this.publishedAt = publishedAt;
        this.popularityScore = popularityScore;
    }

    public String getItemId() {
        return itemId;
    }

    public String getCategory() {
        return category;
    }

    public Set<String> getTags() {
        return tags;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public double getPopularityScore() {
        return popularityScore;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ContentItem that = (ContentItem) o;
        return itemId.equals(that.itemId);
    }

    @Override
    public int hashCode() {
        return itemId.hashCode();
    }

    @Override
    public String toString() {
        return "ContentItem{id='%s', category='%s'}".formatted(itemId, category);
    }
}
