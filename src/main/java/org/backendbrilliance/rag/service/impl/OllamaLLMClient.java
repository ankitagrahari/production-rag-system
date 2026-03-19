package org.backendbrilliance.rag.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.service.LLMClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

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

    @Override
    public String generate(String prompt) {
        log.debug("Generating response with Ollama, prompt length: {}", prompt.length());

        // TODO: Implement Ollama API call
        // For now, return placeholder
        return "Ollama response placeholder";
    }

    @Override
    public String generate(String systemPrompt, String userPrompt) {
        String combinedPrompt = systemPrompt + "\n\n" + userPrompt;
        return generate(combinedPrompt);
    }

    @Override
    public double estimateTokens(String text) {
        // Rough estimate: 1 token per 4 characters
        // TODO: Use actual tokenizer
        return Math.ceil(text.length() / 4.0);
    }

    @Override
    public String getModelName() {
        return model;
    }

    @Override
    public boolean isHealthy() {
        try {
            // TODO: Call Ollama health endpoint
            return true;
        } catch (Exception e) {
            log.error("Ollama health check failed", e);
            return false;
        }
    }
}
