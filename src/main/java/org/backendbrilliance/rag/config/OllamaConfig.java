package org.backendbrilliance.rag.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Configuration
public class OllamaConfig {
    /**
     * WebClient for making HTTP requests to LLM services
     * Non-blocking, reactive HTTP client
     */
    @Bean
    @ConditionalOnMissingBean
    public WebClient webClient() {
        log.info("Creating WebClient for LLM communication");
        return WebClient.builder()
                .build();
    }
}
