package com.recommendation.scoring;

import com.recommendation.scoring.engine.RecommendationScorer;
import com.recommendation.scoring.model.*;
import com.recommendation.scoring.report.ScoreReport;

import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * Demonstrates how to wire your recommendation algorithm output into the scoring system.
 *
 * In production, you would:
 * 1. Log RecommendationEvents each time your algo serves recommendations
 * 2. Collect UserInteractions from your analytics pipeline
 * 3. Periodically run the scorer to produce reports
 */
public class Demo {

    public static void main(String[] args) {
        Instant now = Instant.now();

        // --- Step 1: Define your content catalog ---
        List<ContentItem> catalog = List.of(
                new ContentItem("art-1", "technology", Set.of("AI", "machine-learning"), now, 0.9),
                new ContentItem("art-2", "technology", Set.of("java", "backend"), now, 0.7),
                new ContentItem("art-3", "sports", Set.of("football", "premier-league"), now, 0.8),
                new ContentItem("art-4", "politics", Set.of("election", "policy"), now, 0.4),
                new ContentItem("art-5", "science", Set.of("space", "nasa"), now, 0.3),
                new ContentItem("art-6", "health", Set.of("nutrition", "fitness"), now, 0.5),
                new ContentItem("art-7", "entertainment", Set.of("movies", "streaming"), now, 0.6),
                new ContentItem("art-8", "technology", Set.of("cloud", "aws"), now, 0.2),
                new ContentItem("art-9", "sports", Set.of("cricket", "test-match"), now, 0.15),
                new ContentItem("art-10", "science", Set.of("physics", "quantum"), now, 0.1)
        );

        // --- Step 2: Log what your recommendation algorithm produced ---
        // These are the ranked lists your algo showed to users
        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("ev-1", "user-1",
                        List.of("art-1", "art-3", "art-2", "art-7", "art-5"),  // algo ranked these
                        List.of("art-1", "art-2", "art-5"),                     // user found these relevant
                        now),
                new RecommendationEvent("ev-2", "user-2",
                        List.of("art-3", "art-6", "art-4", "art-1", "art-9"),
                        List.of("art-3", "art-4"),
                        now),
                new RecommendationEvent("ev-3", "user-3",
                        List.of("art-7", "art-2", "art-8", "art-10", "art-4"),
                        List.of("art-7", "art-8", "art-10"),
                        now)
        );

        // --- Step 3: Collect user interaction signals ---
        List<UserInteraction> interactions = List.of(
                // User 1 interactions
                new UserInteraction("user-1", "art-1", InteractionType.IMPRESSION, now),
                new UserInteraction("user-1", "art-3", InteractionType.IMPRESSION, now),
                new UserInteraction("user-1", "art-2", InteractionType.IMPRESSION, now),
                new UserInteraction("user-1", "art-7", InteractionType.IMPRESSION, now),
                new UserInteraction("user-1", "art-5", InteractionType.IMPRESSION, now),
                new UserInteraction("user-1", "art-1", InteractionType.CLICK, now, 45000),
                new UserInteraction("user-1", "art-2", InteractionType.CLICK, now, 30000),
                new UserInteraction("user-1", "art-5", InteractionType.CLICK, now, 20000),
                new UserInteraction("user-1", "art-3", InteractionType.SKIP, now),
                new UserInteraction("user-1", "art-1", InteractionType.LIKE, now),
                new UserInteraction("user-1", "art-1", InteractionType.SHARE, now),

                // User 2 interactions
                new UserInteraction("user-2", "art-3", InteractionType.IMPRESSION, now),
                new UserInteraction("user-2", "art-6", InteractionType.IMPRESSION, now),
                new UserInteraction("user-2", "art-4", InteractionType.IMPRESSION, now),
                new UserInteraction("user-2", "art-3", InteractionType.CLICK, now, 60000),
                new UserInteraction("user-2", "art-4", InteractionType.CLICK, now, 5000),  // bounce
                new UserInteraction("user-2", "art-3", InteractionType.BOOKMARK, now),
                new UserInteraction("user-2", "art-6", InteractionType.DISMISS, now),

                // User 3 interactions
                new UserInteraction("user-3", "art-7", InteractionType.IMPRESSION, now),
                new UserInteraction("user-3", "art-2", InteractionType.IMPRESSION, now),
                new UserInteraction("user-3", "art-8", InteractionType.IMPRESSION, now),
                new UserInteraction("user-3", "art-7", InteractionType.CLICK, now, 35000),
                new UserInteraction("user-3", "art-8", InteractionType.CLICK, now, 15000),
                new UserInteraction("user-3", "art-7", InteractionType.COMMENT, now)
        );

        // --- Step 4: Configure and run the scorer ---
        // Baseline = what a "most popular" algorithm would recommend (for serendipity)
        Set<String> baselinePopularItems = Set.of("art-1", "art-3", "art-7");

        RecommendationScorer scorer = new RecommendationScorer.Builder()
                .withK(5)
                .withDwellThresholdMs(10_000)
                .withCatalogSize(catalog.size())
                .withBaselineItems(baselinePopularItems)
                .build();

        // Items that were actually recommended (for diversity/novelty analysis)
        List<ContentItem> recommendedContent = catalog.stream()
                .filter(item -> Set.of("art-1", "art-2", "art-3", "art-4",
                        "art-5", "art-6", "art-7", "art-8", "art-9", "art-10")
                        .contains(item.getItemId()))
                .toList();

        ScoreReport report = scorer.score(events, interactions, recommendedContent);

        // --- Step 5: Print the report ---
        System.out.println(report);

        // --- Step 6: Access individual metrics programmatically ---
        System.out.println("=== Quick Access Examples ===");
        System.out.printf("CTR:        %.2f%%%n", report.getUserMetrics().get("click_through_rate") * 100);
        System.out.printf("NDCG@5:     %.4f%n", report.getOwnerMetrics().get("ndcg@5"));
        System.out.printf("Precision@5:%.4f%n", report.getOwnerMetrics().get("precision@5"));
        System.out.printf("Coverage:   %.1f%%%n", report.getOwnerMetrics().get("catalog_coverage") * 100);
    }
}
