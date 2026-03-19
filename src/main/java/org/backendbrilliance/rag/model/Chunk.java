package org.backendbrilliance.rag.model;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.util.Map;

@Data
@RequiredArgsConstructor
@ToString
public class Chunk {

    private String id;
    private String documentId;
    private String text;
    private float[] embedding;
    private int position;
    private int tokenCount;
    private double relevanceScore;
    private Map<String, String> metadata;
}
