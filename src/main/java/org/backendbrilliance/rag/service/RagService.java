package org.backendbrilliance.rag.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.QueryResult;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final RetrievalService retrievalService;
    private final RankingService rankingService;
    private final GenerationService generationService;
    private final LLMClient llmClient;

    /**
     * Main RAG pipeline
     * @param query User question
     * @return Answer with metrics
     */
    public Mono<QueryResult> query(String query) {
        log.info("Processing RAG query: {}", query);

        long startTime = System.currentTimeMillis();

        // Step 1: Retrieve relevant documents
        List<Chunk> retrieved = retrievalService.retrieve(query, 50);
        log.debug("Retrieved {} documents", retrieved.size());

        // Step 2: Rerank for quality
        List<Chunk> reranked = rankingService.rerank(query, retrieved, 10);
        log.debug("Reranked to {} documents", reranked.size());

        // Step 3: Generate answer
        Mono<String> answer = generationService.generate(query, reranked);
        log.debug("Generated answer");

        // Build result
        long endTime = System.currentTimeMillis();
        return answer.flatMap(text -> {
                QueryResult result = QueryResult.builder()
                        .query(query)
                        .retrievedChunks(reranked)
                        .answer(text)
                        .totalLatencyMs(endTime - startTime)
                        .generationMetrics(generationService.getLastMetrics())
                        .build();

                return Mono.just(result);
            })
            .doOnSuccess(result -> log.info("Query completed in {} ms", endTime - startTime))
            .doOnError(error -> {
                log.error("Error processing query {}", error.getMessage());
                throw new RuntimeException("Query processing failed", error);
            });
    }

    /**
     * Asynchronous RAG pipeline (reactive, WebFlux)
     */
    public Mono<QueryResult> queryAsync(String query) {
        return queryAsync(query, 50);
    }

    public Mono<QueryResult> queryAsync(String query, int retrieveTopK) {
        log.info("Processing async RAG query: {}", query);

        long startTime = System.currentTimeMillis();

        return retrievalService.retrieveAsync(query, retrieveTopK)
                .flatMap(retrieved -> {
                    log.info("Retrieved {} documents", retrieved.size());
                    return Mono.just(rankingService.rerank(query, retrieved, retrieveTopK));
                })
                .flatMap(reranked -> generationService.generate(query, reranked))
                .flatMap(generatedAnswer -> {

                    long endTime = System.currentTimeMillis();
                    QueryResult result = QueryResult.builder()
                            .query(query)
//                            .retrievedChunks(reranked)
                            .answer(generatedAnswer)
                            .totalLatencyMs(endTime - startTime)
                            .generationMetrics(generationService.getLastMetrics())
                            .build();

                    log.info("Async query completed in {} ms", endTime - startTime);
                    return Mono.just(result);
                })
                .doOnError(error -> {
                    log.error("Error in async query processing: {}", error.getMessage());
                })
                .onErrorReturn(QueryResult.builder()
                        .query(query)
                        .answer("Error processing query")
                        .build());
    }

    /**
     * Health check: verify all services are available
     */
    public Mono<Boolean> isHealthy() {
        return Mono.zip(
                retrievalService.isHealthy(),
                generationService.isHealthy(),
                llmClient.isHealthy())
            .map(tupl3 -> tupl3.getT1() && tupl3.getT2() && tupl3.getT3())
            .doOnSuccess(healthy -> log.info("Health check: {}", Boolean.TRUE.equals(healthy) ? "UP" : "DOWN"))
            .onErrorReturn(false);
    }
}
