package com.ai.v1.chatAI.controller;

import com.ai.v1.chatAI.DAO.ChatHistory;
import com.ai.v1.chatAI.DTO.ChatTitleRequest;
import com.ai.v1.chatAI.DTO.ChatTitleResponse;
import com.ai.v1.chatAI.service.ChatHistoryService;

import io.jsonwebtoken.Claims;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/chatHistory")
// CORS is now configured globally via application.yml and a config bean
public class ChatHistoryController {

    @Autowired
    private ChatHistoryService chatHistoryService;

    // Create or Update Chat History
    @PostMapping("/title")
    public Mono<org.springframework.http.ResponseEntity<Map<String, String>>> createChatHistoryTitle(
            @RequestBody ChatTitleRequest chatTitleRequest, @RequestHeader("Authorization") String authHeader) {
        return chatHistoryService.createChatHistoryTitle(chatTitleRequest, authHeader);
    }

    // Get All Chat History for a User
    @GetMapping("/titles")
    public Flux<ChatTitleResponse> getAllChatHistoryTitleByUser(@RequestHeader("Authorization") String authHeader) {
        return chatHistoryService.getAllChatHistoryTitleByUser(authHeader);
    }

    // Get specific Chat by ID (Optional)
    @GetMapping("/chat/{chatId}")
    public Mono<ChatHistory> getChatById(@PathVariable String chatId) {
        return chatHistoryService.getChatById(chatId);
    }
}
