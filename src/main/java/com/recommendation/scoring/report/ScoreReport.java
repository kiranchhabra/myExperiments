package com.recommendation.scoring.report;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregated scoring report containing all computed metrics.
 * Separates user-facing relevance metrics from owner/business metrics.
 */
public class ScoreReport {

    private final Instant generatedAt;
    private final int totalEvents;
    private final int totalInteractions;
    private final Map<String, Double> userMetrics;
    private final Map<String, Double> ownerMetrics;

    public ScoreReport(int totalEvents, int totalInteractions,
                       Map<String, Double> userMetrics,
                       Map<String, Double> ownerMetrics) {
        this.generatedAt = Instant.now();
        this.totalEvents = totalEvents;
        this.totalInteractions = totalInteractions;
        this.userMetrics = new LinkedHashMap<>(userMetrics);
        this.ownerMetrics = new LinkedHashMap<>(ownerMetrics);
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public int getTotalEvents() {
        return totalEvents;
    }

    public int getTotalInteractions() {
        return totalInteractions;
    }

    public Map<String, Double> getUserMetrics() {
        return Map.copyOf(userMetrics);
    }

    public Map<String, Double> getOwnerMetrics() {
        return Map.copyOf(ownerMetrics);
    }

    public Map<String, Double> getAllMetrics() {
        Map<String, Double> all = new LinkedHashMap<>();
        all.putAll(userMetrics);
        all.putAll(ownerMetrics);
        return all;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Recommendation Score Report ===\n");
        sb.append("Generated: ").append(generatedAt).append("\n");
        sb.append("Events evaluated: ").append(totalEvents).append("\n");
        sb.append("Interactions analyzed: ").append(totalInteractions).append("\n");
        sb.append("\n--- User Relevance Metrics ---\n");
        userMetrics.forEach((name, value) ->
                sb.append("  %-35s %.4f%n".formatted(name, value)));
        sb.append("\n--- Owner / Business Metrics ---\n");
        ownerMetrics.forEach((name, value) ->
                sb.append("  %-35s %.4f%n".formatted(name, value)));
        sb.append("===================================\n");
        return sb.toString();
    }
}
