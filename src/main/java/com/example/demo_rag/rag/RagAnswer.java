package com.example.demo_rag.rag;

import java.util.List;

/**
 * RAG 问答返回：answer 为模型回答，sources 为命中的知识片段。
 */
public record RagAnswer(String answer, List<String> sources) {
}
