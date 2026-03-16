package org.backendbrilliance.rag.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.Map;

@Setter
@Getter
@RequiredArgsConstructor
@ToString
public class Chunk {

    private String id;
    private String documentId;
    private String text;
    private float[] embeddings;
    private int positions;
    private Map<String, String> metadata;
}
