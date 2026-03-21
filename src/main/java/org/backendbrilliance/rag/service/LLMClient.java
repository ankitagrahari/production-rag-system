package org.backendbrilliance.rag.service;

import reactor.core.publisher.Mono;

public interface LLMClient {

    /**
     * Generate text response from LLM
     * @param prompt The input prompt
     * @return Generated response text
     */
    Mono<String> generate(String prompt);

    /**
     * Generate with system context
     * @param systemPrompt System instructions
     * @param userPrompt User query
     * @return Generated response
     */
    Mono<String> generate(String systemPrompt, String userPrompt);

    /**
     * Estimate token count for cost calculation
     * @param text Input text
     * @return Estimated token count
     */
    long estimateTokens(String text);

    /**
     * Get model name
     * @return Model name (e.g., "mistral", "claude-3-5-sonnet")
     */
    String getModelName();

    /**
     * Check if LLM is available/healthy
     * @return true if ready to use
     */
    Mono<Boolean> isHealthy();
}
