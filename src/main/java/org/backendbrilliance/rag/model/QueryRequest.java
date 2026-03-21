package org.backendbrilliance.rag.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request model for RAG query endpoint
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueryRequest {
    private String query;
    private Integer topK;  // Number of documents to retrieve (optional)

    public int getTopK() {
        return topK != null ? topK : 10; // Default to 10
    }
}