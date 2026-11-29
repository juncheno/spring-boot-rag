package com.example.demo_rag.rag;

import java.util.Arrays;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 分步冒烟测试，由 application.properties 里的开关控制：
 * rag.test.db / rag.test.embedding / rag.test.chat
 */
@Component
public class StartupChecks implements CommandLineRunner {

    private final Environment env;
    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingModel embeddingModel;
    private final ChatModel chatModel;

    public StartupChecks(Environment env,
                         JdbcTemplate jdbcTemplate,
                         EmbeddingModel embeddingModel,
                         ChatModel chatModel) {
        this.env = env;
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingModel = embeddingModel;
        this.chatModel = chatModel;
    }

    @Override
    public void run(String... args) {
        if (env.getProperty("rag.test.db", Boolean.class, false)) {
            checkDb();
        }
        if (env.getProperty("rag.test.embedding", Boolean.class, false)) {
            checkEmbedding();
        }
        if (env.getProperty("rag.test.chat", Boolean.class, false)) {
            checkChat();
        }
    }

    private void checkDb() {
        try {
            String version = jdbcTemplate.queryForObject("select version()", String.class);
            System.out.println("[DB] 连接成功 -> " + version);
            Integer ext = jdbcTemplate.queryForObject(
                    "select count(*) from pg_extension where extname = 'vector'", Integer.class);
            System.out.println("[DB] pgvector 扩展 " + (ext != null && ext > 0
                    ? "已安装" : "未安装，请执行: CREATE EXTENSION vector;"));
        } catch (Exception e) {
            System.out.println("[DB] 连接失败 -> " + rootMessage(e));
        }
    }

    private void checkEmbedding() {
        try {
            float[] vector = embeddingModel.embed("你好，RAG");
            System.out.println("[Embedding] 调用成功，维度=" + vector.length
                    + "，前3个值=" + Arrays.toString(Arrays.copyOf(vector, Math.min(3, vector.length))));
        } catch (Exception e) {
            System.out.println("[Embedding] 调用失败 -> " + rootMessage(e));
        }
    }

    private void checkChat() {
        try {
            String answer = chatModel.call("用一句话介绍你自己");
            System.out.println("[Chat] 调用成功 -> " + answer);
        } catch (Exception e) {
            System.out.println("[Chat] 调用失败 -> " + rootMessage(e));
        }
    }

    private String rootMessage(Throwable e) {
        Throwable root = e;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return root.getClass().getSimpleName() + ": " + root.getMessage();
    }
}
