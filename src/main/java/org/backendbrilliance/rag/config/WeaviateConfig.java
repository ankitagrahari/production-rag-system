package org.backendbrilliance.rag.config;

import io.weaviate.client6.v1.api.Config;
import io.weaviate.client6.v1.api.WeaviateClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "weaviate.url", matchIfMissing = false)
public class WeaviateConfig {

    @Value("${weaviate.url}")
    private String weaviateUrl;

    @Bean
    public WeaviateClient weaviateClient() {
        log.info("Creating Weaviate client, connecting to: {}", weaviateUrl);

        return WeaviateClient.connectToLocal();
    }
}
