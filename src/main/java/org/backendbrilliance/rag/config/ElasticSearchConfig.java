package org.backendbrilliance.rag.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@ConditionalOnProperty(name="elasticsearch.url", matchIfMissing = false)
public class ElasticSearchConfig {

    @Value("${elasticsearch.url}")
    private String elasticsearchUrl;

    @Bean
    public ElasticsearchClient elasticsearchClient() {
        log.info("Creating Elasticsearch client, connecting to: {}", elasticsearchUrl);

        // TODO: Implement Elasticsearch client configuration
        // For now, return null (will implement in Day 4)
        return null;
    }
}
