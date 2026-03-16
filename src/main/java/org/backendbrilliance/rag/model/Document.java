package org.backendbrilliance.rag.model;


import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Setter
@Getter
@RequiredArgsConstructor
@ToString
public class Document {

    private String id;
    private String content;
    private Map<String, String> metadata;
    private List<Chunk> chunks;
    private LocalDateTime createdAt;
}
