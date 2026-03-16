package org.backendbrilliance.rag.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
@ToString
public class QueryResult {

    private String query;
    private List<Chunk> chunks;
    private String answer;
    private long tokenUsed;
    private double costEstimate;
    private long latencyMS;
    private double confidenceScore;
}
