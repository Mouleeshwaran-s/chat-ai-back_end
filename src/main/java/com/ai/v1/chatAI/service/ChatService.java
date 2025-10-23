package com.ai.v1.chatAI.service;

import com.ai.v1.chatAI.DAO.Chat;
import com.ai.v1.chatAI.repo.ChatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChatService {

    @Autowired
    private ChatRepository chatRepository;
    @Autowired
    private final R2dbcEntityTemplate r2dbcEntityTemplate;

    public ChatService(R2dbcEntityTemplate r2dbcEntityTemplate) {
        this.r2dbcEntityTemplate = r2dbcEntityTemplate;
    }

    // Save Chat
    public Mono<ResponseEntity<Map<String, String>>> saveChat(Chat chat) {
        System.err.println("saveChat called");
        return chatRepository.findByRequestId(chat.getRequestId())
                .flatMap(existing -> {
                    Map<String, String> response = new HashMap<>();
                    System.err.println(existing.getUuid());
                    response.put("message", "Chat already present");
                    return Mono.just(ResponseEntity.status(200).body(response));
                })
                .switchIfEmpty(Mono.defer(() -> {
                    System.err.println("GG");
                    chat.setDateTime(LocalDateTime.now());
                    return r2dbcEntityTemplate.insert(Chat.class).using(chat)
                            .thenReturn(ResponseEntity.status(201).body(Map.of("message", "Chat saved successfully")));
                }));
    }

    // Get all chats grouped by sessionId for a user UUID
    public Mono<Map<String, Object>> getAllChatsByUser(String uuid) {
        return chatRepository.findAllByUuid(uuid)
                .sort(Comparator.comparing(Chat::getDateTime)) // Optional sorting
                .collectList()
                .map(chats -> {
                    Map<String, List<Chat>> grouped = chats.stream()
                            .collect(Collectors.groupingBy(Chat::getSessionId));

                    List<Map<String, List<Chat>>> history = grouped.entrySet().stream()
                            .map(entry -> Map.of(entry.getKey(), entry.getValue()))
                            .toList();

                    Map<String, Object> result = new HashMap<>();
                    result.put("history", history);
                    return result;
                });
    }

    // Fully reactive chat history by uuid + sessionId
    public Mono<Map<String, Object>> getChatHistoryByUserUUIDAndSessionID(String uuid, String sessionId) {
        return chatRepository.findAllByUuidAndSessionId(uuid, sessionId)
                .sort(Comparator.comparing(Chat::getDateTime))
                .collectList()
                .map(chats -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("history", chats);
                    return result;
                });
    }

    // Get all chats
    public Flux<Chat> getAllChats() {
        return chatRepository.findAll();
    }

    // Get chat by ID
    public Mono<Chat> getChatById(String id) {
        return chatRepository.findById(id);
    }

    // Delete chat by ID
    public Mono<Void> deleteChatById(String id) {
        return chatRepository.deleteById(id);
    }
}
