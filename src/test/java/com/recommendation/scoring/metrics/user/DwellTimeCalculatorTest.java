package com.recommendation.scoring.metrics.user;

import com.recommendation.scoring.model.InteractionType;
import com.recommendation.scoring.model.UserInteraction;
import org.junit.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.*;

public class DwellTimeCalculatorTest {

    private final Instant now = Instant.now();

    @Test
    public void averageDwellTime() {
        DwellTimeCalculator calc = new DwellTimeCalculator();
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.CLICK, now, 5000),
                new UserInteraction("u1", "item2", InteractionType.CLICK, now, 15000),
                new UserInteraction("u1", "item3", InteractionType.CLICK, now, 30000)
        );

        double avg = calc.averageDwellTimeMs(interactions);
        assertEquals(16666.666, avg, 1.0);
    }

    @Test
    public void bounceRateWithCustomThreshold() {
        DwellTimeCalculator calc = new DwellTimeCalculator(10_000);
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.CLICK, now, 3000),  // bounce
                new UserInteraction("u1", "item2", InteractionType.CLICK, now, 5000),  // bounce
                new UserInteraction("u1", "item3", InteractionType.CLICK, now, 20000), // read
                new UserInteraction("u1", "item4", InteractionType.CLICK, now, 60000)  // read
        );

        assertEquals(0.5, calc.bounceRate(interactions), 1e-9);
        assertEquals(0.5, calc.meaningfulReadRate(interactions), 1e-9);
    }

    @Test
    public void bounceRateWithNoClicks() {
        DwellTimeCalculator calc = new DwellTimeCalculator();
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.IMPRESSION, now)
        );
        assertEquals(0.0, calc.bounceRate(interactions), 1e-9);
    }

    @Test
    public void ignoresNonClickInteractions() {
        DwellTimeCalculator calc = new DwellTimeCalculator();
        List<UserInteraction> interactions = List.of(
                new UserInteraction("u1", "item1", InteractionType.LIKE, now, 5000),
                new UserInteraction("u1", "item1", InteractionType.CLICK, now, 20000)
        );

        assertEquals(20000.0, calc.averageDwellTimeMs(interactions), 1e-9);
    }
}
