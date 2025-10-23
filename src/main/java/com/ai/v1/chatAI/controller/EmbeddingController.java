package com.ai.v1.chatAI.controller;

import com.ai.v1.chatAI.service.RagService;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat/data")
// @CrossOrigin(origins = "http://localhost:4200")
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;
    @Autowired
    private RagService ragService;

    @Autowired
    public EmbeddingController(@Qualifier("vertexAiEmbeddingModel") EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/ai/embedding")
    public Map embed(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        EmbeddingResponse embeddingResponse = this.embeddingModel.embedForResponse(List.of(message));
        // ragService.addDocuments();
        return Map.of("embedding", embeddingResponse);
    }
}
