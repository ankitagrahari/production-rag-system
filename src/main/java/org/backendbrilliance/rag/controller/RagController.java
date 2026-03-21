package org.backendbrilliance.rag.controller;

import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.model.QueryRequest;
import org.backendbrilliance.rag.model.QueryResult;
import org.backendbrilliance.rag.service.RagService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;

    /**
     * Main RAG query endpoint
     * POST /api/rag/query
     *
     * @param request Query request with user question
     * @return Answer with retrieved documents and metrics
     */
    @PostMapping("/query")
    Mono<ResponseEntity<QueryResult>> queryRag(@RequestBody QueryRequest queryRequest) {
        log.info("Received RAG query: {}", queryRequest.getQuery());

        try {
            Mono<QueryResult> result = ragService.query(queryRequest.getQuery());
            return result.flatMap(r -> Mono.just(ResponseEntity.ok(r)));

        } catch (Exception e) {
            log.error("Error processing query", e);
            return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
        }
    }

    /**
     * Async RAG query endpoint (better for WebFlux)
     * POST /api/rag/query-async
     * Returns Mono<QueryResult> for reactive processing
     */
    @PostMapping("/query-async")
    public Mono<ResponseEntity<QueryResult>> queryAsync(@RequestBody QueryRequest request) {
        log.info("Received async RAG query: {}", request.getQuery());

        return ragService.queryAsync(request.getQuery())
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    /**
     * Health check endpoint
     * GET /api/rag/health
     *
     * @return Health status
     */
    @GetMapping("/health")
    public Mono<ResponseEntity<HealthResponse>> health() {
        log.debug("Health check requested");

        return ragService.isHealthy()
                .doOnSuccess(response -> {
                    log.info("RAG health check response: {}", response);
                })
                .thenReturn(
                        ResponseEntity.status(HttpStatus.OK.value())
                                .body(HealthResponse.builder()
                                        .status("UP")
                                        .healthy(true)
                                        .build())
                );
    }

    /**
     * Simple ping endpoint
     * GET /api/rag/ping
     *
     * @return Pong message
     */
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }

    /**
     * Health response DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HealthResponse {
        private String status;
        private boolean healthy;
    }

}
