package com.recommendation.scoring.engine;

import com.recommendation.scoring.metrics.owner.*;
import com.recommendation.scoring.metrics.user.*;
import com.recommendation.scoring.model.ContentItem;
import com.recommendation.scoring.model.RecommendationEvent;
import com.recommendation.scoring.model.UserInteraction;
import com.recommendation.scoring.report.ScoreReport;

import java.util.*;

/**
 * The main orchestrator that runs all metrics and produces a ScoreReport.
 *
 * Usage:
 *   RecommendationScorer scorer = new RecommendationScorer.Builder()
 *       .withK(10)
 *       .withDwellThresholdMs(15000)
 *       .withBaselineItems(popularItems)
 *       .withCatalogSize(5000)
 *       .build();
 *
 *   ScoreReport report = scorer.score(events, interactions, contentItems);
 *   System.out.println(report);
 */
public class RecommendationScorer {

    private final int k;
    private final ClickThroughRateCalculator ctrCalc;
    private final DwellTimeCalculator dwellCalc;
    private final EngagementScoreCalculator engagementCalc;
    private final PrecisionAtKCalculator precisionCalc;
    private final RecallAtKCalculator recallCalc;
    private final NDCGCalculator ndcgCalc;
    private final MRRCalculator mrrCalc;
    private final CatalogCoverageCalculator coverageCalc;
    private final DiversityCalculator diversityCalc;
    private final NoveltyCalculator noveltyCalc;
    private final SerendipityCalculator serendipityCalc;
    private final int catalogSize;
    private final Set<String> baselineItems;

    private RecommendationScorer(Builder builder) {
        this.k = builder.k;
        this.catalogSize = builder.catalogSize;
        this.baselineItems = builder.baselineItems;
        this.ctrCalc = new ClickThroughRateCalculator();
        this.dwellCalc = new DwellTimeCalculator(builder.dwellThresholdMs);
        this.engagementCalc = builder.engagementWeights != null
                ? new EngagementScoreCalculator(builder.engagementWeights)
                : new EngagementScoreCalculator();
        this.precisionCalc = new PrecisionAtKCalculator(k);
        this.recallCalc = new RecallAtKCalculator(k);
        this.ndcgCalc = new NDCGCalculator(k);
        this.mrrCalc = new MRRCalculator();
        this.coverageCalc = new CatalogCoverageCalculator();
        this.diversityCalc = new DiversityCalculator();
        this.noveltyCalc = new NoveltyCalculator();
        this.serendipityCalc = new SerendipityCalculator();
    }

    /**
     * Run all metrics and produce a comprehensive score report.
     *
     * @param events         recommendation events (what was recommended + ground truth relevance)
     * @param interactions   raw user interactions (clicks, likes, shares, etc.)
     * @param contentItems   content metadata (for diversity/novelty calculations); can be empty
     * @return a complete ScoreReport
     */
    public ScoreReport score(List<RecommendationEvent> events,
                             List<UserInteraction> interactions,
                             List<ContentItem> contentItems) {

        Map<String, Double> userMetrics = new LinkedHashMap<>();
        Map<String, Double> ownerMetrics = new LinkedHashMap<>();

        // --- User Relevance Metrics ---
        userMetrics.put("click_through_rate", ctrCalc.calculate(interactions));
        userMetrics.put("avg_dwell_time_ms", dwellCalc.averageDwellTimeMs(interactions));
        userMetrics.put("bounce_rate", dwellCalc.bounceRate(interactions));
        userMetrics.put("meaningful_read_rate", dwellCalc.meaningfulReadRate(interactions));
        userMetrics.put("engagement_score_per_impression", engagementCalc.scorePerImpression(interactions));
        userMetrics.put("skip_rate", engagementCalc.skipRate(interactions));

        // --- Owner / Business Metrics ---
        ownerMetrics.put("precision@" + k, precisionCalc.averageAcrossEvents(events));
        ownerMetrics.put("recall@" + k, recallCalc.averageAcrossEvents(events));
        ownerMetrics.put("ndcg@" + k, ndcgCalc.averageAcrossEvents(events));
        ownerMetrics.put("mrr", mrrCalc.calculate(events));

        if (catalogSize > 0) {
            ownerMetrics.put("catalog_coverage", coverageCalc.calculate(events, catalogSize));
        }

        if (!contentItems.isEmpty()) {
            ownerMetrics.put("category_diversity", diversityCalc.categoryDiversity(contentItems));
            ownerMetrics.put("tag_diversity", diversityCalc.tagDiversity(contentItems));
            ownerMetrics.put("category_entropy", diversityCalc.categoryEntropy(contentItems));
            ownerMetrics.put("novelty", noveltyCalc.averageNovelty(contentItems));
        }

        if (baselineItems != null && !baselineItems.isEmpty()) {
            ownerMetrics.put("serendipity", serendipityCalc.averageAcrossEvents(events, baselineItems));
        }

        return new ScoreReport(events.size(), interactions.size(), userMetrics, ownerMetrics);
    }

    public int getK() {
        return k;
    }

    // --- Builder ---

    public static class Builder {
        private int k = 10;
        private long dwellThresholdMs = 10_000;
        private int catalogSize = 0;
        private Set<String> baselineItems = Set.of();
        private Map<com.recommendation.scoring.model.InteractionType, Double> engagementWeights;

        public Builder withK(int k) {
            this.k = k;
            return this;
        }

        public Builder withDwellThresholdMs(long dwellThresholdMs) {
            this.dwellThresholdMs = dwellThresholdMs;
            return this;
        }

        public Builder withCatalogSize(int catalogSize) {
            this.catalogSize = catalogSize;
            return this;
        }

        public Builder withBaselineItems(Set<String> baselineItems) {
            this.baselineItems = baselineItems;
            return this;
        }

        public Builder withEngagementWeights(
                Map<com.recommendation.scoring.model.InteractionType, Double> weights) {
            this.engagementWeights = weights;
            return this;
        }

        public RecommendationScorer build() {
            return new RecommendationScorer(this);
        }
    }
}
