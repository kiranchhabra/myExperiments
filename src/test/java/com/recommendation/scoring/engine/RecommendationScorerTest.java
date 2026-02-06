package com.recommendation.scoring.engine;

import com.recommendation.scoring.model.*;
import com.recommendation.scoring.report.ScoreReport;
import org.junit.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class RecommendationScorerTest {

    private final Instant now = Instant.now();

    @Test
    public void fullScoringPipeline() {
        RecommendationScorer scorer = new RecommendationScorer.Builder()
                .withK(3)
                .withDwellThresholdMs(10_000)
                .withCatalogSize(10)
                .withBaselineItems(Set.of("popular1", "popular2"))
                .build();

        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("e1", "u1",
                        List.of("a", "b", "c", "d", "e"),
                        List.of("a", "c"),
                        now)
        );

        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "a", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "b", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "c", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "a", InteractionType.CLICK, now, 25000),
                new UserInteraction("u1", "c", InteractionType.CLICK, now, 30000),
                new UserInteraction("u1", "a", InteractionType.LIKE, now),
                new UserInteraction("u1", "b", InteractionType.SKIP, now)
        );

        List<ContentItem> items = List.of(
                new ContentItem("a", "tech", Set.of("java"), now, 0.8),
                new ContentItem("b", "sports", Set.of("football"), now, 0.3),
                new ContentItem("c", "tech", Set.of("python"), now, 0.5)
        );

        ScoreReport report = scorer.score(events, interactions, items);

        assertNotNull(report);
        assertEquals(1, report.getTotalEvents());
        assertEquals(7, report.getTotalInteractions());

        // User metrics should be present
        assertTrue(report.getUserMetrics().containsKey("click_through_rate"));
        assertTrue(report.getUserMetrics().containsKey("avg_dwell_time_ms"));
        assertTrue(report.getUserMetrics().containsKey("bounce_rate"));
        assertTrue(report.getUserMetrics().containsKey("engagement_score_per_impression"));
        assertTrue(report.getUserMetrics().containsKey("skip_rate"));

        // Owner metrics should be present
        assertTrue(report.getOwnerMetrics().containsKey("precision@3"));
        assertTrue(report.getOwnerMetrics().containsKey("recall@3"));
        assertTrue(report.getOwnerMetrics().containsKey("ndcg@3"));
        assertTrue(report.getOwnerMetrics().containsKey("mrr"));
        assertTrue(report.getOwnerMetrics().containsKey("catalog_coverage"));
        assertTrue(report.getOwnerMetrics().containsKey("category_diversity"));
        assertTrue(report.getOwnerMetrics().containsKey("novelty"));
        assertTrue(report.getOwnerMetrics().containsKey("serendipity"));

        // Verify some specific values
        double ctr = report.getUserMetrics().get("click_through_rate");
        assertEquals(2.0 / 3.0, ctr, 1e-9); // 2 clicks / 3 impressions

        double precision = report.getOwnerMetrics().get("precision@3");
        assertEquals(2.0 / 3.0, precision, 1e-9); // a,c relevant in top 3

        double bounceRate = report.getUserMetrics().get("bounce_rate");
        assertEquals(0.0, bounceRate, 1e-9); // both clicks have dwell > 10s
    }

    @Test
    public void minimalConfiguration() {
        RecommendationScorer scorer = new RecommendationScorer.Builder().build();

        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("e1", "u1",
                        List.of("a", "b"),
                        List.of("a"),
                        now)
        );

        ScoreReport report = scorer.score(events, List.of(), List.of());

        assertNotNull(report);
        assertFalse(report.getOwnerMetrics().isEmpty());
        assertEquals(10, scorer.getK()); // default K
    }

    @Test
    public void reportToString() {
        RecommendationScorer scorer = new RecommendationScorer.Builder()
                .withK(5)
                .withCatalogSize(100)
                .build();

        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("e1", "u1",
                        List.of("a", "b", "c"),
                        List.of("a"),
                        now)
        );

        ScoreReport report = scorer.score(events, List.of(), List.of());
        String output = report.toString();

        assertTrue(output.contains("Recommendation Score Report"));
        assertTrue(output.contains("User Relevance Metrics"));
        assertTrue(output.contains("Owner / Business Metrics"));
    }
}
