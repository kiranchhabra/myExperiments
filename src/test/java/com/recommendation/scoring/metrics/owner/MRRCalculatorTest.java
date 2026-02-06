package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.RecommendationEvent;
import org.junit.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.*;

public class MRRCalculatorTest {

    private final MRRCalculator calc = new MRRCalculator();
    private final Instant now = Instant.now();

    @Test
    public void relevantItemAtPosition1() {
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("a", "b", "c"),
                List.of("a"),
                now
        );
        assertEquals(1.0, calc.reciprocalRank(event), 1e-9);
    }

    @Test
    public void relevantItemAtPosition3() {
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("x", "y", "a"),
                List.of("a"),
                now
        );
        assertEquals(1.0 / 3.0, calc.reciprocalRank(event), 1e-9);
    }

    @Test
    public void noRelevantItem() {
        RecommendationEvent event = new RecommendationEvent(
                "e1", "u1",
                List.of("x", "y", "z"),
                List.of("a"),
                now
        );
        assertEquals(0.0, calc.reciprocalRank(event), 1e-9);
    }

    @Test
    public void meanAcrossMultipleEvents() {
        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("e1", "u1", List.of("a", "b"), List.of("a"), now),    // RR=1.0
                new RecommendationEvent("e2", "u2", List.of("x", "a"), List.of("a"), now),    // RR=0.5
                new RecommendationEvent("e3", "u3", List.of("x", "y"), List.of("a"), now)     // RR=0.0
        );

        assertEquals(0.5, calc.calculate(events), 1e-9);
    }
}
