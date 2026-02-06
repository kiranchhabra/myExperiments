package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;
import org.junit.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.*;

public class PrecisionRecallTest {

    private final Instant now = Instant.now();

    @Test
    public void precisionAtK_perfectRecommendations() {
        PrecisionAtKCalculator calc = new PrecisionAtKCalculator(3);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c", "d", "e"),
                List.of("a", "b", "c"),
                now
        );

        assertEquals(1.0, calc.calculate(event), 1e-9);
    }

    @Test
    public void precisionAtK_partialMatch() {
        PrecisionAtKCalculator calc = new PrecisionAtKCalculator(5);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c", "d", "e"),
                List.of("a", "c"),
                now
        );

        // 2 relevant out of top 5
        assertEquals(0.4, calc.calculate(event), 1e-9);
    }

    @Test
    public void precisionAtK_noMatch() {
        PrecisionAtKCalculator calc = new PrecisionAtKCalculator(3);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c"),
                List.of("x", "y"),
                now
        );

        assertEquals(0.0, calc.calculate(event), 1e-9);
    }

    @Test
    public void recallAtK_allRelevantFound() {
        RecallAtKCalculator calc = new RecallAtKCalculator(5);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c", "d", "e"),
                List.of("a", "c"),
                now
        );

        // Both relevant items found in top 5
        assertEquals(1.0, calc.calculate(event), 1e-9);
    }

    @Test
    public void recallAtK_partialRecall() {
        RecallAtKCalculator calc = new RecallAtKCalculator(3);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c", "d", "e"),
                List.of("a", "d", "e"),
                now
        );

        // Only "a" is in top 3, "d" and "e" are at positions 4 and 5
        assertEquals(1.0 / 3.0, calc.calculate(event), 1e-9);
    }

    @Test
    public void recallAtK_noRelevantItems() {
        RecallAtKCalculator calc = new RecallAtKCalculator(3);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c"),
                List.of(),
                now
        );

        assertEquals(0.0, calc.calculate(event), 1e-9);
    }

    @Test
    public void averageAcrossMultipleEvents() {
        PrecisionAtKCalculator precCalc = new PrecisionAtKCalculator(2);

        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("e1", "u1", List.of("a", "b"), List.of("a", "b"), now),
                new RecommendationEvent("e2", "u2", List.of("c", "d"), List.of("x", "y"), now)
        );

        // Event 1: precision=1.0, Event 2: precision=0.0 => average=0.5
        assertEquals(0.5, precCalc.averageAcrossEvents(events), 1e-9);
    }
}
