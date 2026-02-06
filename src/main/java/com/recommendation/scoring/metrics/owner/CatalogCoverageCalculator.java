package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Catalog Coverage: what percentage of your total content catalog gets recommended?
 *
 * Coverage = |unique items recommended| / |total items in catalog|
 *
 * Low coverage means your algorithm keeps recommending the same popular items
 * and ignoring the long tail. This creates a "rich get richer" problem where
 * popular content keeps getting shown while new/niche content never gets discovered.
 *
 * As an owner, you want reasonable coverage to ensure your content investment pays off
 * and users discover the breadth of your catalog.
 */
public class CatalogCoverageCalculator {

    public double calculate(List<RecommendationEvent> events, int totalCatalogSize) {
        if (totalCatalogSize <= 0) return 0.0;

        Set<String> recommendedItems = new HashSet<>();
        for (RecommendationEvent event : events) {
            recommendedItems.addAll(event.getRecommendedItemIds());
        }

        return (double) recommendedItems.size() / totalCatalogSize;
    }

    /**
     * Returns the set of item IDs that were never recommended — the "cold" items.
     * Useful for diagnosing coverage problems.
     */
    public Set<String> unrecommendedItems(List<RecommendationEvent> events,
                                           Set<String> allCatalogItemIds) {
        Set<String> recommended = new HashSet<>();
        for (RecommendationEvent event : events) {
            recommended.addAll(event.getRecommendedItemIds());
        }

        Set<String> unrecommended = new HashSet<>(allCatalogItemIds);
        unrecommended.removeAll(recommended);
        return unrecommended;
    }
}
