package com.recommendation.scoring.metrics.user;

import com.recommendation.scoring.model.InteractionType;
import com.recommendation.scoring.model.UserInteraction;
import org.junit.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.*;

public class ClickThroughRateCalculatorTest {

    private final ClickThroughRateCalculator calc = new ClickThroughRateCalculator();
    private final Instant now = Instant.now();

    @Test
    public void ctrWithClicksAndImpressions() {
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item2", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item3", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item4", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item1", InteractionType.CLICK, now),
                new UserInteraction("u1", "item3", InteractionType.CLICK, now)
        );

        assertEquals(0.5, calc.calculate(interactions), 1e-9);
    }

    @Test
    public void ctrWithNoImpressions() {
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.CLICK, now)
        );
        assertEquals(0.0, calc.calculate(interactions), 1e-9);
    }

    @Test
    public void ctrWithNoClicks() {
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item2", InteractionType.IMPRESSION, now)
        );
        assertEquals(0.0, calc.calculate(interactions), 1e-9);
    }

    @Test
    public void ctrForSpecificUser() {
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.IMPRESSION, now),
                new UserInteraction("u1", "item1", InteractionType.CLICK, now),
                new UserInteraction("u2", "item1", InteractionType.IMPRESSION, now),
                new UserInteraction("u2", "item2", InteractionType.IMPRESSION, now)
        );

        assertEquals(1.0, calc.calculateForUser(interactions, "u1"), 1e-9);
        assertEquals(0.0, calc.calculateForUser(interactions, "u2"), 1e-9);
    }

    @Test
    public void emptyInteractions() {
        assertEquals(0.0, calc.calculate(List.of()), 1e-9);
    }
}
