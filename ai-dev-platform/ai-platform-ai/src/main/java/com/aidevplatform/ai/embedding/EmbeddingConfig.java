package com.aidevplatform.ai.embedding;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmbeddingConfig {

    @Value("${ai.embedding.api-key:}")
    private String apiKey;

    @Value("${ai.embedding.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${ai.embedding.model:text-embedding-3-small}")
    private String modelName;

    @Value("${ai.milvus.host:localhost}")
    private String milvusHost;

    @Value("${ai.milvus.port:19530}")
    private int milvusPort;

    @Value("${ai.milvus.collection:knowledge_base}")
    private String collectionName;

    @Value("${ai.milvus.dimension:1536}")
    private int dimension;

    @Bean
    public EmbeddingModel embeddingModel() {
        return OpenAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "ai.milvus.enabled", havingValue = "true")
    public EmbeddingStore<TextSegment> milvusEmbeddingStore() {
        return MilvusEmbeddingStore.builder()
                .host(milvusHost)
                .port(milvusPort)
                .collectionName(collectionName)
                .dimension(dimension)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "ai.milvus.enabled", havingValue = "false", matchIfMissing = true)
    public EmbeddingStore<TextSegment> inMemoryEmbeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }
}
