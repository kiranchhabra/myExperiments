package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;
import org.junit.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.*;

public class NDCGCalculatorTest {

    private final Instant now = Instant.now();

    @Test
    public void perfectRanking() {
        NDCGCalculator calc = new NDCGCalculator(5);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c", "d", "e"),
                List.of("a", "b", "c"),
                now
        );

        // All 3 relevant items are at the top — perfect ranking
        assertEquals(1.0, calc.calculate(event), 1e-9);
    }

    @Test
    public void worstRanking() {
        NDCGCalculator calc = new NDCGCalculator(5);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("x", "y", "a", "b", "c"),
                List.of("a", "b", "c"),
                now
        );

        // Relevant items pushed to positions 3,4,5 instead of 1,2,3
        double ndcg = calc.calculate(event);
        assertTrue("NDCG should be between 0 and 1 for imperfect ranking, got " + ndcg,
                ndcg > 0.0 && ndcg < 1.0);
    }

    @Test
    public void noRelevantItems() {
        NDCGCalculator calc = new NDCGCalculator(3);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c"),
                List.of(),
                now
        );

        assertEquals(0.0, calc.calculate(event), 1e-9);
    }

    @Test
    public void singleRelevantAtTop() {
        NDCGCalculator calc = new NDCGCalculator(3);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c"),
                List.of("a"),
                now
        );

        // 1 relevant item at position 1 — perfect for that 1 item
        assertEquals(1.0, calc.calculate(event), 1e-9);
    }

    @Test
    public void singleRelevantAtBottom() {
        NDCGCalculator calc = new NDCGCalculator(3);
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("x", "y", "a"),
                List.of("a"),
                now
        );

        // Relevant item at position 3 instead of 1
        // DCG = 1/log2(4) = 0.5, IDCG = 1/log2(2) = 1.0
        double expected = (1.0 / (Math.log(4) / Math.log(2))) / (1.0 / (Math.log(2) / Math.log(2)));
        assertEquals(expected, calc.calculate(event), 1e-9);
    }
}
