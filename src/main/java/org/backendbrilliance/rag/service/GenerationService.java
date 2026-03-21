package org.backendbrilliance.rag.service;

import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.GenerationMetrics;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Service for generating answers from LLM
 * Takes query + context, produces grounded answer
 */
public interface GenerationService {

    /**
     * Generate answer based on retrieved context
     * @param query User question
     * @param chunks Retrieved context
     * @return Generated answer
     */
    Mono<String> generate(String query, List<Chunk> chunks);

    /**
     * Generate with explicit prompt template
     * @param systemPrompt System instructions
     * @param query User question
     * @param context Retrieved context
     * @return Generated answer
     */
    Mono<String> generate(String systemPrompt, String query, List<Chunk> context);

    /**
     * Get metrics from last generation
     * @return Metrics (tokens, cost, latency)
     */
    GenerationMetrics getLastMetrics();

    /**
     * Check if generation service is healthy
     * @return true if LLM is available
     */
    Mono<Boolean> isHealthy();
}
