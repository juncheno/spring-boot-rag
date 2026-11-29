package com.example.demo_rag.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class AiConfig {

    /**
     * 百炼 text-embedding-v4，OpenAI 兼容协议。
     */
    @Bean
    public EmbeddingModel embeddingModel(
            @Value("${dashscope.api-key}") String apiKey,
            @Value("${dashscope.base-url}") String baseUrl,
            @Value("${dashscope.embedding-model}") String model,
            @Value("${spring.ai.vectorstore.pgvector.dimensions:1024}") int dimensions) {
        return OpenAiEmbeddingModel.builder()
                .options(OpenAiEmbeddingOptions.builder()
                        .apiKey(apiKey)
                        .baseUrl(baseUrl)
                        .model(model)
                        .dimensions(dimensions)
                        .build())
                .build();
    }

    /**
     * DeepSeek，OpenAI 兼容协议。
     */
    @Bean
    public ChatModel chatModel(
            @Value("${deepseek.api-key}") String apiKey,
            @Value("${deepseek.base-url}") String baseUrl,
            @Value("${deepseek.chat-model}") String model) {
        return OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .apiKey(apiKey)
                        .baseUrl(baseUrl)
                        .model(model)
                        .build())
                .build();
    }

    /**
     * pgvector 向量库常驻装配（RagService 依赖它，不能条件化）。
     * 构建时会建表并尝试 CREATE EXTENSION vector，所以要求 rag_demo 已存在。
     */
    @Bean
    public VectorStore vectorStore(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel,
            @Value("${spring.ai.vectorstore.pgvector.table-name:vector_store}") String tableName,
            @Value("${spring.ai.vectorstore.pgvector.dimensions:1024}") int dimensions) {
        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName(tableName)
                .dimensions(dimensions)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(true)
                .build();
    }
}
