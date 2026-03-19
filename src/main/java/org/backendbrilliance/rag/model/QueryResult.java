package org.backendbrilliance.rag.model;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueryResult {

    private String query;
    private List<Chunk> retrievedChunks;
    private String answer;
    private long totalTokensUsed;
    private double totalCost;
    private long totalLatencyMs;
    private double confidenceScore;
    private GenerationMetrics generationMetrics;
}
