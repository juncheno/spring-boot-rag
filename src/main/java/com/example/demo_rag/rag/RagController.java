package com.example.demo_rag.rag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    /**
     * 示例：GET /rag/ask?question=StarlightDB 的查询引擎叫什么？
     */
    @GetMapping("/ask")
    public RagAnswer ask(@RequestParam("question") String question) {
        return ragService.ask(question);
    }
}
