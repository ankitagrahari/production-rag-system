package org.backendbrilliance.rag.service;

import org.backendbrilliance.rag.model.Chunk;

import java.util.List;

/**
 * Service for reranking retrieved documents
 * Improves quality of top-k results
 */
public interface RankingService {

    /**
     * Rerank chunks by relevance to query
     * @param query Original search query
     * @param chunks Chunks to rerank
     * @param topK Keep top-k results
     * @return Reranked chunks
     */
    List<Chunk> rerank(String query, List<Chunk> chunks, int topK);

    /**
     * Get relevance score for single query-document pair
     * @param query Query
     * @param chunk Document chunk
     * @return Relevance score 0-1
     */
    double scoreRelevance(String query, Chunk chunk);
}
