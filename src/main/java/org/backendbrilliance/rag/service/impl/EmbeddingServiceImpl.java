package org.backendbrilliance.rag.service.impl;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.service.EmbeddingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Embedding service using Ollama's embedding model
 * Generates vector representations of text for semantic search
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "embeddings.provider", havingValue = "ollama", matchIfMissing = false)
@RequiredArgsConstructor
public class EmbeddingServiceImpl implements EmbeddingService {

    private final WebClient webClient;
    private final Gson gson = new Gson();

    @Value("${embeddings.url}")
    private String embeddingUrl;

    @Value("${embeddings.model:nomic-embed-text}")
    private String model;

    private static final int EMBEDDING_DIMENSION = 768;  // nomic-embed-text dimension


    @Override
    public Mono<float[]> embed(String text) {
        log.debug("Embedding text with {}, length: {}", model, text.length());

        try {
            // Build request
            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", model);
            requestBody.addProperty("input", text);

            // Call Ollama embedding API
            return webClient.post()
                    .uri(embeddingUrl + "/api/embed")
                    .bodyValue(gson.toJson(requestBody))
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .flatMap(res -> {
                        log.debug("Received embedding response, length: {}", res.length());
                        return parseEmbedding(res);
                    })
                    .doOnError(error -> log.error("Error generating embedding: {}", error.getMessage()))
                    .onErrorReturn(new float[EMBEDDING_DIMENSION]);
        } catch (Exception e) {
            log.error("Error generating embedding", e);
            throw new RuntimeException("Failed to generate embedding", e);
        }
    }

    @Override
    public Mono<List<float[]>> embedBatch(List<String> texts) {
        log.debug("Batch embedding {} texts", texts.size());

        return Flux.fromIterable(texts)
                .flatMap(text -> embed(text))
                .collectList()
                .doOnSuccess(embeddings -> log.debug("Batch embedding completed, got {} embeddings", embeddings.size()))
                .doOnError(error -> log.error("Error in batch embedding: {}", error.getMessage()));
    }

    @Override
    public int getDimension() {
        return EMBEDDING_DIMENSION;
    }

    /**
     * Parse embedding response
     * Response format: {"model": "...", "embeddings": [[...]]}
     */
    private Mono<float[]> parseEmbedding(String response) {
        try {
            JsonObject responseBody = gson.fromJson(response, JsonObject.class);

            // Check if embeddings exist
            if (!responseBody.has("embeddings") || responseBody.get("embeddings").isJsonNull()) {
                log.warn("No embeddings in response");
                return Mono.just(new float[EMBEDDING_DIMENSION]);
            }

            JsonArray embeddingArray = responseBody.getAsJsonArray("embeddings");

            // Check if array is empty
            if (embeddingArray.isEmpty()) {
                log.warn("Embeddings array is empty");
                return Mono.just(new float[EMBEDDING_DIMENSION]);
            }

            // Get first embedding
            JsonArray firstEmbedding = embeddingArray.get(0).getAsJsonArray();

            // Convert to float array
            float[] embedding = new float[firstEmbedding.size()];
            for (int i = 0; i < firstEmbedding.size(); i++) {
                embedding[i] = firstEmbedding.get(i).getAsFloat();
            }

            log.debug("Parsed embedding with {} dimensions", embedding.length);
            return Mono.just(embedding);

        } catch (Exception e) {
            log.error("Error parsing embedding response: {}", e.getMessage());
            return Mono.just(new float[EMBEDDING_DIMENSION]);
        }
    }
}
