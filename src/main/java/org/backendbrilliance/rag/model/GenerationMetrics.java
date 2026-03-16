package org.backendbrilliance.rag.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@RequiredArgsConstructor
@ToString
public class GenerationMetrics {

    private String model;
    private long inputTokens;
    private long outputTokens;
    private long generationTimeMS;
    private double estimatedCost;
}
