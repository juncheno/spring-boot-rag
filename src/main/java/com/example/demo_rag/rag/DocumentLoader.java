package com.example.demo_rag.rag;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

//@Component
//@ConditionalOnProperty(name = "rag.vectorstore.enabled", havingValue = "true")
public class DocumentLoader implements CommandLineRunner {

    /**
     * 固定 id：PgVectorStore 对 id 做 upsert，重复启动不会产生重复数据。
     */
    private static final List<Document> DOCUMENTS = List.of(
            new Document("11111111-1111-1111-1111-111111111101",
                    "StarlightDB is a serverless graph database designed for real-time analytics on complex, interconnected data.",
                    Map.of()),
            new Document("11111111-1111-1111-1111-111111111102",
                    "The core of StarlightDB is its 'Quantum-Leap' query engine, which uses speculative execution to deliver query results up to 100x faster than traditional graph databases.",
                    Map.of()),
            new Document("11111111-1111-1111-1111-111111111103",
                    "StarlightDB features 'Chrono-Sync' for effortless time-travel queries, allowing developers to query the state of their graph at any point in the past.",
                    Map.of()),
            new Document("11111111-1111-1111-1111-111111111104",
                    "StarlightDB includes a built-in visualization tool called 'Nebula' that renders interactive 3D graphs directly within the development environment for easier analysis.",
                    Map.of()),
            new Document("11111111-1111-1111-1111-111111111105",
                    "Security in StarlightDB is handled by 'Cosmic Shield', which provides end-to-end encryption and fine-grained access control at the node and edge level.",
                    Map.of()));

    private final VectorStore vectorStore;

    public DocumentLoader(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(String... args) {
        vectorStore.add(DOCUMENTS);
        System.out.println("Documents loaded into VectorStore. =====================");
    }
}
