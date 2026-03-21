package org.backendbrilliance.rag.service;

import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Service for generating embeddings (vector representations of text)
 * Used to store in Weaviate for semantic search
 */
public interface EmbeddingService {

    /**
     * Embed a single text
     * @param text Text to embed
     * @return Embedding vector
     */
    Mono<float[]> embed(String text);

    /**
     * Embed multiple texts (batch)
     * @param texts Texts to embed
     * @return List of embeddings
     */
    Mono<List<float[]>> embedBatch(List<String> texts);

    /**
     * Get embedding dimension
     * @return Vector size
     */
    int getDimension();
}
