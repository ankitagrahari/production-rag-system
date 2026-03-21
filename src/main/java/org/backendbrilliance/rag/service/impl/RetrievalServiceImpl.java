package org.backendbrilliance.rag.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.service.EmbeddingService;
import org.backendbrilliance.rag.service.RetrievalService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetrievalServiceImpl implements RetrievalService {

    private final EmbeddingService embeddingService;

    @Override
    public List<Chunk> retrieve(String query, int topK) {
        log.debug("Retrieving {} chunks for query: {}", topK, query);

        try {
            // Step 1: Get query embedding
            Mono<float[]> queryEmbedding = embeddingService.embed(query);
            log.debug("Generated query embedding with {} dimensions", queryEmbedding);

            // Step 2: Vector search in Weaviate
            List<Chunk> vectorResults = vectorSearch(query, topK);
            log.debug("Vector search returned {} results", vectorResults.size());

            // Step 3: BM25 search in Elasticsearch
            List<Chunk> bm25Results = bm25Search(query, topK);
            log.debug("BM25 search returned {} results", bm25Results.size());

            // Step 4: Merge and deduplicate results
            List<Chunk> merged = mergeResults(vectorResults, bm25Results, topK);
            log.debug("Merged and deduplicated to {} results", merged.size());

            return merged;

        } catch (Exception e) {
            log.error("Error in retrieval", e);
            throw new RuntimeException("Retrieval failed", e);
        }
    }

    /**
     * Reactive version of retrieve
     * Use this in async endpoints
     */
    public Mono<List<Chunk>> retrieveAsync(String query, int topK) {
        log.debug("Async retrieving {} chunks for query: {}", topK, query);

        return embeddingService.embed(query)
                .flatMap(queryEmbedding -> {
                    log.debug("Generated query embedding with {} dimensions", queryEmbedding.length);

                    // Step 2: Vector search in Weaviate
                    return vectorSearchAsync(query, topK)
                            .flatMap(vectorResults -> {
                                log.debug("Vector search returned {} results", vectorResults.size());

                                // Step 3: BM25 search in Elasticsearch
                                return bm25SearchAsync(query, topK)
                                        .map(bm25Results -> {
                                            log.debug("BM25 search returned {} results", bm25Results.size());

                                            // Step 4: Merge results
                                            return mergeResults(vectorResults, bm25Results, topK);
                                        });
                            });
                })
                .doOnError(error -> {
                    log.error("Error in async retrieval: {}", error.getMessage());
                })
                .onErrorReturn(new ArrayList<>());  // Return empty list on error
    }

    @Override
    public List<Chunk> vectorSearch(String query, int topK) {
        log.debug("Vector search for query: {}, topK: {}", query, topK);

        try {
            // TODO: Implement actual Weaviate search
            // For now, return empty list (no documents ingested yet)
            return new ArrayList<>();

        } catch (Exception e) {
            log.error("Vector search failed", e);
            return new ArrayList<>();
        }
    }

    /**
     * Reactive vector search
     */
    public Mono<List<Chunk>> vectorSearchAsync(String query, int topK) {
        log.debug("Async vector search for query: {}", query);

        // TODO: Implement actual Weaviate search
        return Mono.just(new ArrayList<>());
    }


    @Override
    public List<Chunk> bm25Search(String query, int topK) {
        log.debug("BM25 search for query: {}, topK: {}", query, topK);

        try {
            // TODO: Implement actual Elasticsearch search
            // For now, return empty list (no documents indexed yet)
            return new ArrayList<>();

        } catch (Exception e) {
            log.error("BM25 search failed", e);
            return new ArrayList<>();
        }
    }

    /**
     * Reactive BM25 search
     */
    public Mono<List<Chunk>> bm25SearchAsync(String query, int topK) {
        log.debug("Async BM25 search for query: {}", query);

        // TODO: Implement actual Elasticsearch search
        return Mono.just(new ArrayList<>());
    }

    @Override
    public Mono<Boolean> isHealthy() {
        log.debug("Checking RetrievalService health");

        try {
            // Check if we can generate embeddings
            return embeddingService.embed("health check")
                    .flatMap(embeddings -> Mono.just(embeddings.length>0))
                    .doOnError(error -> log.error("Embedding Model health check failed! {}", error.getMessage()))
                    .onErrorReturn(false);
        } catch (Exception e) {
            log.error("RetrievalService health check failed", e);
            return Mono.just(false);
        }
    }

    /**
     * Merge results from vector and BM25 search
     * Deduplicate and keep top-k
     */
    private List<Chunk> mergeResults(List<Chunk> vectorResults,
            List<Chunk> bm25Results, int topK) {
        // Simple merge: combine both lists, deduplicate by chunk ID, keep top-k
        // TODO: Implement proper score combination (vector + BM25)

        // Add vector results first (assume higher quality)
        List<Chunk> merged = new ArrayList<>(vectorResults);

        // Add BM25 results (deduplicate)
        for (Chunk chunk : bm25Results) {
            if (merged.stream().noneMatch(c -> c.getId().equals(chunk.getId()))) {
                merged.add(chunk);
            }
        }

        // Keep only top-k
        return merged.stream()
                .limit(topK)
                .toList();
    }
}
