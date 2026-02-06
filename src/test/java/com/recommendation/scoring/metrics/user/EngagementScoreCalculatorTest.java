package com.recommendation.scoring.metrics.user;

import com.recommendation.scoring.model.InteractionType;
import com.recommendation.scoring.model.UserInteraction;
import org.junit.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.*;

public class EngagementScoreCalculatorTest {

    private final EngagementScoreCalculator calc = new EngagementScoreCalculator();
    private final Instant now = Instant.now();

    @Test
    public void totalScoreWithDefaultWeights() {
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.CLICK, now),     // 1.0
                new UserInteraction("u1", "item1", InteractionType.LIKE, now),      // 2.0
                new UserInteraction("u1", "item2", InteractionType.SHARE, now)      // 5.0
        );

        assertEquals(8.0, calc.totalScore(interactions), 1e-9);
    }

    @Test
    public void scorePerImpression() {
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item2", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item1", InteractionType.CLICK, now),     // 1.0
                new UserInteraction("u1", "item1", InteractionType.LIKE, now)       // 2.0
        );

        // total score = 3.0, impressions = 2
        assertEquals(1.5, calc.scorePerImpression(interactions), 1e-9);
    }

    @Test
    public void skipRate() {
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item2", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item3", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item2", InteractionType.SKIP, now)
        );

        assertEquals(1.0 / 3.0, calc.skipRate(interactions), 1e-9);
    }

    @Test
    public void dismissReducesScore() {
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.DISMISS, now)   // -2.0
        );

        assertEquals(-2.0, calc.totalScore(interactions), 1e-9);
    }
}
