package org.backendbrilliance.rag.service.impl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.service.LLMClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Service
@ConditionalOnProperty(name = "ollama.url", matchIfMissing = false)
@RequiredArgsConstructor
public class OllamaLLMClient implements LLMClient {

    private final WebClient webClient;

    @Value("${ollama.url}")
    private String ollamaUrl;

    @Value("${ollama.model:mistral}")
    private String model;

    @Value("${ollama.timeout-seconds:30}")
    private long timeoutSeconds;

    /**
     * POST http://localhost:11434/api/generate
     * GET http://localhost:11434/api/tags
     * @param prompt The input prompt
     * @return
     */
    @Override
    public Mono<String> generate(String prompt) {
        log.debug("Generating response with Ollama model {} prompt length: {}", model, prompt.length());
        Gson  gson = new Gson();
        JsonObject  object = new JsonObject();
        object.addProperty("model", model);
        object.addProperty("prompt", prompt);
        object.addProperty("stream", false);

        String requestJson = gson.toJson(object);

        return webClient
                .post()
                .uri(ollamaUrl+"/api/generate")
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(requestJson)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .flatMap(responseObj -> {
                    JsonObject responseJson = gson.fromJson(responseObj, JsonObject.class);
                    return Mono.just(responseJson.get("response").getAsString());
                })
                .doOnSuccess(success -> log.info("Generated response is of {} length", success.length()))
                .doOnError(error -> {
                    log.error("Error generating response for ollama model {}", model, error);
                    throw new RuntimeException("Failed to generate text from Ollama",error);
                });
    }

    @Override
    public Mono<String> generate(String systemPrompt, String userPrompt) {
        String combinedPrompt = systemPrompt + "\n\n" + userPrompt;
        return generate(combinedPrompt);
    }

    @Override
    public long estimateTokens(String text) {
        // Rough estimate: 1 token per 4 characters
        // TODO: Use actual tokenizer
        long estimatedToken = Math.round(text.length()/4.0);
        log.info("Estimated token length is {}", estimatedToken);
        return estimatedToken;
    }

    @Override
    public String getModelName() {
        return model;
    }

    @Override
    public Mono<Boolean> isHealthy() {
        try {
            log.info("Ollama LLM client health check");
            return webClient.get()
                    .uri(ollamaUrl + "/api/tags")
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .flatMap(response  -> Mono.just(!response.isEmpty()))
                    .doOnError(error -> log.error("Ollama Health check failed!, {}", error.getMessage()))
                    .onErrorReturn(false);
        } catch (Exception e) {
            log.error("Ollama health check failed", e);
            return Mono.just(false);
        }
    }
}
