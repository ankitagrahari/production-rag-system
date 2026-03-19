package org.backendbrilliance.rag.model;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Data
@RequiredArgsConstructor
@ToString
public class GenerationMetrics {

    private String model;
    private long inputTokens;
    private long outputTokens;
    private long generationTimeMs;
    private double estimatedCostUsd;
    private String status;

    public long getTotalTokens() {
        return inputTokens + outputTokens;
    }

    public double getCostPerToken() {
        return estimatedCostUsd / getTotalTokens();
    }
}
