package com.recommendation.scoring.metrics.owner;

import com.recommendation.scoring.model.ContentItem;
import com.recommendation.scoring.model.RecommendationEvent;
import org.junit.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class DiversityCoverageTest {

    private final Instant now = Instant.now();

    @Test
    public void catalogCoverage_full() {
        CatalogCoverageCalculator calc = new CatalogCoverageCalculator();
        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("e1", "u1", List.of("a", "b", "c"), List.of(), now),
                new RecommendationEvent("e2", "u2", List.of("d", "e"), List.of(), now)
        );

        // 5 unique items recommended out of catalog of 10
        assertEquals(0.5, calc.calculate(events, 10), 1e-9);
    }

    @Test
    public void catalogCoverage_withOverlap() {
        CatalogCoverageCalculator calc = new CatalogCoverageCalculator();
        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("e1", "u1", List.of("a", "b"), List.of(), now),
                new RecommendationEvent("e2", "u2", List.of("b", "c"), List.of(), now)
        );

        // 3 unique items (a, b, c) out of 6
        assertEquals(0.5, calc.calculate(events, 6), 1e-9);
    }

    @Test
    public void unrecommendedItems() {
        CatalogCoverageCalculator calc = new CatalogCoverageCalculator();
        List<RecommendationEvent> events = List.of(
                new RecommendationEvent("e1", "u1", List.of("a", "b"), List.of(), now)
        );

        Set<String> cold = calc.unrecommendedItems(events, Set.of("a", "b", "c", "d"));
        assertEquals(Set.of("c", "d"), cold);
    }

    @Test
    public void categoryDiversity_allDifferent() {
        DiversityCalculator calc = new DiversityCalculator();
        List<ContentItem> items = List.of(
                new ContentItem("1", "sports", Set.of(), now, 0.5),
                new ContentItem("2", "tech", Set.of(), now, 0.5),
                new ContentItem("3", "politics", Set.of(), now, 0.5)
        );

        assertEquals(1.0, calc.categoryDiversity(items), 1e-9);
    }

    @Test
    public void categoryDiversity_allSame() {
        DiversityCalculator calc = new DiversityCalculator();
        List<ContentItem> items = List.of(
                new ContentItem("1", "tech", Set.of(), now, 0.5),
                new ContentItem("2", "tech", Set.of(), now, 0.5),
                new ContentItem("3", "tech", Set.of(), now, 0.5)
        );

        assertEquals(1.0 / 3.0, calc.categoryDiversity(items), 1e-9);
    }

    @Test
    public void tagDiversity_noOverlap() {
        DiversityCalculator calc = new DiversityCalculator();
        List<ContentItem> items = List.of(
                new ContentItem("1", "tech", Set.of("java", "spring"), now, 0.5),
                new ContentItem("2", "tech", Set.of("python", "django"), now, 0.5)
        );

        // No shared tags => Jaccard distance = 1.0
        assertEquals(1.0, calc.tagDiversity(items), 1e-9);
    }

    @Test
    public void tagDiversity_fullOverlap() {
        DiversityCalculator calc = new DiversityCalculator();
        List<ContentItem> items = List.of(
                new ContentItem("1", "tech", Set.of("java", "spring"), now, 0.5),
                new ContentItem("2", "tech", Set.of("java", "spring"), now, 0.5)
        );

        // Identical tags => Jaccard distance = 0.0
        assertEquals(0.0, calc.tagDiversity(items), 1e-9);
    }

    @Test
    public void categoryEntropy_evenDistribution() {
        DiversityCalculator calc = new DiversityCalculator();
        List<ContentItem> items = List.of(
                new ContentItem("1", "tech", Set.of(), now, 0.5),
                new ContentItem("2", "sports", Set.of(), now, 0.5),
                new ContentItem("3", "politics", Set.of(), now, 0.5),
                new ContentItem("4", "science", Set.of(), now, 0.5)
        );

        // 4 categories with 1 item each = maximum entropy = 1.0
        assertEquals(1.0, calc.categoryEntropy(items), 1e-9);
    }
}
