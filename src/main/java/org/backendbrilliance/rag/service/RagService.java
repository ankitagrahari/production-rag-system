package org.backendbrilliance.rag.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.QueryResult;
import org.springframework.stereotype.Service;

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
    public QueryResult query(String query) {
        log.info("Processing RAG query: {}", query);

        long startTime = System.currentTimeMillis();

        try {
            // Step 1: Retrieve relevant documents
            List<Chunk> retrieved = retrievalService.retrieve(query, 50);
            log.debug("Retrieved {} documents", retrieved.size());

            // Step 2: Rerank for quality
            List<Chunk> reranked = rankingService.rerank(query, retrieved, 10);
            log.debug("Reranked to {} documents", reranked.size());

            // Step 3: Generate answer
            String answer = generationService.generate(query, reranked);
            log.debug("Generated answer");

            // Build result
            long endTime = System.currentTimeMillis();
            QueryResult result = QueryResult.builder()
                    .query(query)
                    .retrievedChunks(reranked)
                    .answer(answer)
                    .totalLatencyMs(endTime - startTime)
                    .generationMetrics(generationService.getLastMetrics())
                    .build();

            log.info("Query completed in {} ms", endTime - startTime);
            return result;

        } catch (Exception e) {
            log.error("Error processing query", e);
            throw new RuntimeException("Query processing failed", e);
        }
    }

    /**
     * Health check: verify all services are available
     */
    public boolean isHealthy() {
        return retrievalService.isHealthy() &&
                generationService.isHealthy() &&
                llmClient.isHealthy();
    }
}
