package org.backendbrilliance.rag.model;


import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@RequiredArgsConstructor
@ToString
public class Document {

    private String id;
    private String title;
    private String content;
    private String source;
    private Map<String, String> metadata;
    private List<Chunk> chunks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
