package com.ai.v1.chatAI.controller;

import com.ai.v1.chatAI.service.RagService;

import reactor.core.publisher.Mono;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.codec.multipart.FilePart;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/doc")
// @CrossOrigin(origins = "http://localhost:4200")
public class RagController {

    private final RagService ragService;

    @Autowired
    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    // --- Upload PDF/Word ---
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<Map<String, Object>>> uploadDocument(@RequestPart("file") FilePart file)
            throws IOException {
        return ragService.processAndStore(file);
    }

    // --- Search relevant chunks ---
    @GetMapping("/search")
    public Mono<List<Map<String, Object>>> searchDocuments(@RequestParam("query") String query,
            @RequestParam(value = "topK", defaultValue = "5") int topK) {
        return ragService.search(query, topK);
    }
}
