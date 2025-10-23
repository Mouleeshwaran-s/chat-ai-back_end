package com.ai.v1.chatAI.service;

import com.ai.v1.chatAI.DAO.Chat;
import com.ai.v1.chatAI.DAO.ChatHistory;
import com.ai.v1.chatAI.DTO.ChatTitleRequest;
import com.ai.v1.chatAI.DTO.ChatTitleResponse;
import com.ai.v1.chatAI.repo.ChatHistoryRepository;
import com.ai.v1.chatAI.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatHistoryService {
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    @Autowired
    private ChatHistoryRepository chatHistoryRepository;
    @Autowired
    private AiService aiService;
    @Autowired
    private final R2dbcEntityTemplate r2dbcEntityTemplate;

    public ChatHistoryService(R2dbcEntityTemplate r2dbcEntityTemplate) {
        this.r2dbcEntityTemplate = r2dbcEntityTemplate;
    }

    // Fully reactive version of saveChatHistory
    public Mono<ResponseEntity<Map<String, String>>> createChatHistoryTitle(ChatTitleRequest chatTitleRequest,
            String authHeader) {
        return chatHistoryRepository.findById(chatTitleRequest.getSessionId())
                .flatMap(existingChat -> {
                    // If chat already exists
                    Map<String, String> response = new HashMap<>();
                    response.put("message", "Title already present");
                    response.put("title", "already_exists");
                    response.put("success", "false");
                    return Mono.just(ResponseEntity.status(200).body(response));
                })
                .switchIfEmpty(
                        Mono.fromCallable(() -> aiService.getChatTitle(chatTitleRequest))
                                .flatMap(titleMono -> titleMono
                                        // check if title response is untitled or empty then return the Try again
                                        // message
                                        .flatMap(title -> {
                                            System.out.println("Generated Title: " + title);
                                            if (title == null || title.trim().isEmpty()
                                                    || title.equalsIgnoreCase("untitled")) {
                                                Map<String, String> response = new HashMap<>();
                                                response.put("message",
                                                        "Failed to generate a valid title. Please try again.");
                                                response.put("title", title);
                                                response.put("success", "false");
                                                return Mono.just(ResponseEntity.status(200).body(response));
                                            } else {
                                                // move the save db logic inside else to save the title to the database
                                                // and return the response
                                                ChatHistory chatHistory = new ChatHistory();
                                                chatHistory.setSessionId(chatTitleRequest.getSessionId());
                                                chatHistory.setTitle(title);
                                                chatHistory.setUuid(getUserEmail(authHeader));
                                                chatHistory.setDateTime(LocalDateTime.now());
                                                return r2dbcEntityTemplate.insert(ChatHistory.class)
                                                        .using(chatHistory)
                                                        .map(savedChat -> {
                                                            Map<String, String> response = new HashMap<>();
                                                            response.put("message", "Title saved successfully");
                                                            response.put("title", savedChat.getTitle());
                                                            response.put("success", "true");
                                                            return ResponseEntity.status(201).body(response);
                                                        });

                                            }
                                        }))
                                .onErrorResume(e -> {
                                    Map<String, String> response = new HashMap<>();
                                    response.put("error", "Failed to save title: " + e.getMessage());
                                    response.put("title", "");
                                    response.put("success", "false");
                                    return Mono.just(ResponseEntity.status(500).body(response));
                                }));
    }

    // Reactive retrieval of all chat history by user UUID
    public Flux<ChatTitleResponse> getAllChatHistoryTitleByUser(String authHeader) {
        String userEmail = getUserEmail(authHeader);

        return chatHistoryRepository.findByUuidOrderByDateTimeDesc(userEmail)
                .map(chatHistory -> new ChatTitleResponse(
                        chatHistory.getSessionId(),
                        chatHistory.getTitle()
                ));
    }


    // Fully reactive getChatById
    public Mono<ChatHistory> getChatById(String id) {
        return chatHistoryRepository.findById(id);
    }

    public String getUserEmail(String authHeader) {
        String token = authHeader.replace("Bearer ", "");

        // Get claims from token
        Claims claims = jwtTokenProvider.getClaims(token);

        return claims.getSubject();
    }
}
