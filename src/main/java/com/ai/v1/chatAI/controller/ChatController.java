package com.ai.v1.chatAI.controller;

import com.ai.v1.chatAI.DAO.Chat;
import com.ai.v1.chatAI.security.JwtTokenProvider;
import com.ai.v1.chatAI.service.ChatService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/chat/data")
// @CrossOrigin(origins = "http://localhost:4200")
public class ChatController {

    @Autowired
    private ChatService chatService;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    // Save chat
    @PostMapping
    public Mono<ResponseEntity<Map<String, String>>> saveChat(@RequestBody Chat chat, @RequestHeader("Authorization") String authHeader) {
        // Extract raw token
        String token = authHeader.replace("Bearer ", "");

        // Get claims from token
        Claims claims = jwtTokenProvider.getClaims(token);

        String username = claims.getSubject();
        System.err.println(username);
        return chatService.saveChat(chat);
    }

    // Get all chats for a user UUID, grouped by sessionId
    @GetMapping("/all")
    public Mono<ResponseEntity<Map<String, Object>>> getAllChatsByUser(@RequestHeader("Authorization") String authHeader) {
        // Extract raw token
        String token = authHeader.replace("Bearer ", "");

        // Get claims from token
        Claims claims = jwtTokenProvider.getClaims(token);

        String userEmail = claims.getSubject();
        return chatService.getAllChatsByUser(userEmail)
                .map(ResponseEntity::ok);
    }

    // Get chat history for a user UUID and session ID
    @GetMapping("/{sessionId}")
    public Mono<ResponseEntity<Map<String, Object>>> getChatHistoryByUserUUIDAndSessionID(
            @PathVariable String sessionId, @RequestHeader("Authorization") String authHeader) {
        // Extract raw token
        String token = authHeader.replace("Bearer ", "");

        // Get claims from token
        Claims claims = jwtTokenProvider.getClaims(token);

        String userEmail = claims.getSubject();
        return chatService.getChatHistoryByUserUUIDAndSessionID(userEmail, sessionId)
                .map(ResponseEntity::ok);
    }

    // Get all chats
    @GetMapping
    public Flux<Chat> getAllChats() {
        return chatService.getAllChats();
    }

    // Get chat by ID
    @GetMapping("/chatId/{id}")
    public Mono<ResponseEntity<Chat>> getChatById(@PathVariable String id) {
        return chatService.getChatById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    // Delete chat by ID
    @DeleteMapping("/chatId/{id}")
    public Mono<ResponseEntity<Void>> deleteChatById(@PathVariable String id) {
        return chatService.deleteChatById(id)
                .then(Mono.just(ResponseEntity.noContent().build()));
    }
}
