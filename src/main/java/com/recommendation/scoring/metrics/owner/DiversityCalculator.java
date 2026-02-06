package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.ContentItem;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Intra-List Diversity (ILD): measures how varied the recommendations are within a single list.
 *
 * If all recommendations are from the same category/topic, diversity is low — the user
 * is stuck in a filter bubble. High diversity means the list covers multiple interests.
 *
 * Two approaches:
 * 1. Category diversity: how many distinct categories appear in the top-K
 * 2. Tag-based diversity: average pairwise Jaccard distance between item tag sets
 *
 * As an owner, you want a balance — too little diversity = filter bubble,
 * too much diversity = incoherent/random-feeling recommendations.
 */
public class DiversityCalculator {

    /**
     * Category diversity: ratio of unique categories to total items in the list.
     * Score of 1.0 means every item is from a different category.
     */
    public double categoryDiversity(List<ContentItem> recommendedItems) {
        if (recommendedItems.isEmpty()) return 0.0;

        long uniqueCategories = recommendedItems.stream()
                .map(ContentItem::getCategory)
                .distinct()
                .count();

        return (double) uniqueCategories / recommendedItems.size();
    }

    /**
     * Average pairwise Jaccard distance between item tag sets.
     * Jaccard distance = 1 - |A ∩ B| / |A ∪ B|
     *
     * Score of 1.0 means items share no tags (maximum diversity).
     * Score of 0.0 means all items have identical tags (no diversity).
     */
    public double tagDiversity(List<ContentItem> recommendedItems) {
        if (recommendedItems.size() < 2) return 0.0;

        double totalDistance = 0.0;
        int pairs = 0;

        for (int i = 0; i < recommendedItems.size(); i++) {
            for (int j = i + 1; j < recommendedItems.size(); j++) {
                totalDistance += jaccardDistance(
                        recommendedItems.get(i).getTags(),
                        recommendedItems.get(j).getTags()
                );
                pairs++;
            }
        }

        return totalDistance / pairs;
    }

    /**
     * Category distribution entropy (Shannon entropy normalized to [0,1]).
     * Measures how evenly distributed the categories are.
     * High entropy = even spread across categories. Low = concentrated in few categories.
     */
    public double categoryEntropy(List<ContentItem> recommendedItems) {
        if (recommendedItems.isEmpty()) return 0.0;

        Map<String, Long> categoryCounts = recommendedItems.stream()
                .collect(Collectors.groupingBy(ContentItem::getCategory, Collectors.counting()));

        int n = recommendedItems.size();
        int numCategories = categoryCounts.size();
        if (numCategories <= 1) return 0.0;

        double entropy = 0.0;
        for (long count : categoryCounts.values()) {
            double p = (double) count / n;
            if (p > 0) {
                entropy -= p * (Math.log(p) / Math.log(2));
            }
        }

        double maxEntropy = Math.log(numCategories) / Math.log(2);
        return entropy / maxEntropy;
    }

    private double jaccardDistance(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) return 0.0;

        Set<String> union = new HashSet<>(a);
        union.addAll(b);

        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);

        return 1.0 - (double) intersection.size() / union.size();
    }
}
