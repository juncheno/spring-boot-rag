package com.example.demo_rag.rag;

import java.util.List;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class RagService {

    private static final int TOP_K = 4;

    private final VectorStore vectorStore;
    private final ChatModel chatModel;

    public RagService(VectorStore vectorStore, ChatModel chatModel) {
        this.vectorStore = vectorStore;
        this.chatModel = chatModel;
    }

    /**
     * 用户提问 -> 向量检索 topK -> 拼进 prompt -> DeepSeek 回答。
     */
    public RagAnswer ask(String question) {
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(TOP_K)
                        .build());
        if (documents == null) {
            documents = List.of();
        }

        List<String> texts = documents.stream()
                .map(Document::getText)
                .distinct()
                .toList();
        String context = String.join("\n---\n", texts);

        String systemPrompt = """
                你是一个基于知识库的问答助手。请只根据下面提供的资料回答用户的问题；
                如果资料中没有答案，就回答“资料中没有相关信息”，不要编造。

                资料：
                %s
                """.formatted(context);

        Prompt prompt = new Prompt(List.<Message>of(
                new SystemMessage(systemPrompt),
                new UserMessage(question)));

        ChatResponse response = chatModel.call(prompt);
        String answer = response.getResult().getOutput().getText();

        return new RagAnswer(answer, texts);
    }
}
