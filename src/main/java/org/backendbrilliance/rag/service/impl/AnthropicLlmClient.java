package org.backendbrilliance.rag.service.impl;

import com.anthropic.client.AnthropicClient;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.models.messages.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.backendbrilliance.rag.service.LLMClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@ConditionalOnProperty(name = "anthropic.api-key", matchIfMissing = false)
@RequiredArgsConstructor
public class AnthropicLlmClient implements LLMClient {

    private final AnthropicClient anthropicClient;

    @Value("${anthropic.api-key}")
    private String apiKey;

    @Value("${anthropic.model:claude-3-5-sonnet-20241022}")
    private String model;

    @Value("${anthropic.timeout-seconds:30}")
    private long timeoutSeconds;

    @Override
    public Mono<String> generate(String prompt) {
        log.debug("Generating response with Claude, prompt length: {}", prompt.length());

        try{
            MessageCreateParams params = MessageCreateParams.builder()
                    .model(model)
                    .maxTokens(1024)
                    .addUserMessage(prompt)
                    .build();
            Message message = anthropicClient.messages().create(params);

            ContentBlock first = message.content().getFirst();
            String generatedText = first.asText().text();

            log.info("Generated LLM client response is of {} length", generatedText.length());
            return Mono.just(generatedText);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new RuntimeException("Failed to generate response with Anthropic", e);
        }
    }

    @Override
    public Mono<String> generate(String systemPrompt, String userPrompt) {
        // TODO: Use system prompt properly with Anthropic API
        String combinedPrompt = systemPrompt + "\n\n" + userPrompt;
        return generate(combinedPrompt);
    }

    @Override
    public long estimateTokens(String text) {
        //Token Count
        MessageCountTokensParams tokensParams = MessageCountTokensParams
                .builder()
                .model(model)
                .addUserMessage(text)
                .build();
        MessageTokensCount messageTokensCount = anthropicClient.messages().countTokens(tokensParams);

        return messageTokensCount.inputTokens();
    }

    @Override
    public String getModelName() {
        return model;
    }

    @Override
    public Mono<Boolean> isHealthy() {
        try {
            long inputTokens = anthropicClient.messages()
                    .countTokens(MessageCountTokensParams.builder()
                            .model(model)
                            .addUserMessage("ping")
                            .build())
                    .inputTokens();
            return inputTokens > 0L ? Mono.just(true) : Mono.just(false);
        } catch (AnthropicServiceException e) {
            log.error("Validation failed statusCode:{}", e.statusCode(), e);
            return Mono.just(false);
        } catch (Exception e) {
            log.error("Anthropic health check failed", e);
            return Mono.just(false);
        }
    }
}
