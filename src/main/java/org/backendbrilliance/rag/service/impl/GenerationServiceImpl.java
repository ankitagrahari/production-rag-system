package org.backendbrilliance.rag.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.GenerationMetrics;
import org.backendbrilliance.rag.service.GenerationService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenerationServiceImpl implements GenerationService {

    private final OllamaLLMClient llmClient;

    private GenerationMetrics lastMetrics;

    @Override
    public Mono<String> generate(String query, List<Chunk> chunks) {
        log.debug("Generating answer for query: {} with {} context chunks",
                query, chunks.size());

        String systemPrompt = buildSystemPrompt();
        return generate(systemPrompt, query, chunks);
    }

    @Override
    public Mono<String> generate(String systemPrompt, String query, List<Chunk> context) {
        log.debug("Generating with system prompt and {} context chunks", context.size());

        long startTime = System.currentTimeMillis();

        // Step 1: Build full prompt with context
        String fullPrompt = buildFullPrompt(systemPrompt, query, context);

        log.debug("Built prompt with {} characters", fullPrompt.length());

        // Step 2: Estimate tokens before calling LLM
        long inputTokens = llmClient.estimateTokens(fullPrompt);

        // Step 3: Call LLM
        return llmClient.generate(fullPrompt)
                .flatMap(answer -> {
                    long outputTokens = llmClient.estimateTokens(answer);
                    long endTime = System.currentTimeMillis();
                    long generationTimeMs = endTime - startTime;
                    double estimatedCost = estimateCost(inputTokens, outputTokens, llmClient.getModelName());
                    lastMetrics = GenerationMetrics.builder()
                            .model(llmClient.getModelName())
                            .inputTokens(inputTokens)
                            .outputTokens(outputTokens)
                            .generationTimeMs(generationTimeMs)
                            .estimatedCostUsd(estimatedCost)
                            .status("success")
                            .build();
                    return Mono.just(answer);
                })
                .doOnSuccess(answer -> log.info("Generated reply in {}ms", lastMetrics.getGenerationTimeMs()))
                .doOnError(error -> {
                    log.error("Error generating answer {}", error.getMessage());

                    // Return error metric
                    lastMetrics = GenerationMetrics.builder()
                            .model(llmClient.getModelName())
                            .status("error")
                            .build();

                    throw new RuntimeException("Generation failed", error);
                });
    }

    @Override
    public GenerationMetrics getLastMetrics() {
        return lastMetrics != null ? lastMetrics : GenerationMetrics.builder().build();
    }

    @Override
    public Mono<Boolean> isHealthy() {
        log.debug("Checking GenerationService health");
        return llmClient.isHealthy();
    }

    private String buildSystemPrompt() {
        return "You are a helpful assistant that answers questions based on provided documents. " +
                "Always ground your answers in the provided context. " +
                "If the answer is not in the documents, say 'I cannot find this information in the provided documents.'";
    }

    private String buildFullPrompt(String systemPrompt, String query, List<Chunk> context) {
        StringBuilder prompt = new StringBuilder();

        // System prompt
        prompt.append(systemPrompt).append("\n\n");

        // Context
        if (!context.isEmpty()) {
            prompt.append("Documents:\n");
            for (int i = 0; i < context.size(); i++) {
                Chunk chunk = context.get(i);
                prompt.append("[Doc ").append(i + 1).append("]\n");
                prompt.append(chunk.getText()).append("\n\n");
            }
        }

        // Query
        prompt.append("Question: ").append(query).append("\n");
        prompt.append("Answer: ");

        return prompt.toString();
    }

    /**
     * Estimate cost based on model and token usage
     * Ollama: $0 (local)
     * Claude: $3/$15 per 1M tokens (input/output)
     */
    private double estimateCost(long inputTokens, long outputTokens, String model) {
        if (model.contains("mistral") || model.contains("ollama")) {
            return 0.0; // Free (local)
        }

        if (model.contains("claude")) {
            // Claude Sonnet: $3 input, $15 output per 1M tokens
            double inputCost = (inputTokens / 1_000_000.0) * 3.0;
            double outputCost = (outputTokens / 1_000_000.0) * 15.0;
            return inputCost + outputCost;
        }

        return 0.0; // Unknown model
    }
}