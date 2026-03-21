package org.backendbrilliance.rag.service;

import org.backendbrilliance.rag.model.Chunk;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Service for retrieving relevant documents
 * Combines vector search (Weaviate) + BM25 search (Elasticsearch)
 */
public interface RetrievalService {

    /**
     * Retrieve documents using hybrid search
     * @param query Search query
     * @param topK Number of results
     * @return List of relevant chunks
     */
    List<Chunk> retrieve(String query, int topK);
    Mono<List<Chunk>> retrieveAsync(String query, int topK);

    /**
     * Vector search only (semantic)
     * @param query Query
     * @param topK Results to return
     * @return Chunks sorted by relevance
     */
    List<Chunk> vectorSearch(String query, int topK);
    Mono<List<Chunk>> vectorSearchAsync(String query, int topK);

    /**
     * BM25 search only (keyword-based)
     * @param query Query
     * @param topK Results to return
     * @return Chunks sorted by relevance
     */
    List<Chunk> bm25Search(String query, int topK);
    Mono<List<Chunk>> bm25SearchAsync(String query, int topK);

    /**
     * Check if retrieval service is healthy
     * @return true if both Weaviate and Elasticsearch are available
     */
    Mono<Boolean> isHealthy();
}
