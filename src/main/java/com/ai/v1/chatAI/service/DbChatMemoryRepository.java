package com.ai.v1.chatAI.service;

import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.AssistantMessage;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.util.Assert;

import com.ai.v1.chatAI.DAO.Chat;

import reactor.core.publisher.Mono;

@Service
public class DbChatMemoryRepository implements ChatMemoryRepository {

    @Autowired
    private ChatService chatService;

    Map<String, List<Message>> chatMemoryStore = new ConcurrentHashMap<>();

    @Override
    public List<String> findConversationIds() {
        return new ArrayList<>(this.chatMemoryStore.keySet());
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        Assert.hasText(conversationId, "conversationId cannot be null or empty");

        String[] parts = conversationId.split(":");
        String userEmail = parts[0];
        String sessionId = parts[1];

        // Block until we get data (since ChatMemoryRepository is not reactive)
        Map<String, Object> historyMap = chatService
                .getChatHistoryByUserUUIDAndSessionID(userEmail, sessionId)
                .block();

        List<Message> messages = new ArrayList<>();
        if (historyMap != null && historyMap.containsKey("history")) {
            List<Chat> chats = (List<Chat>) historyMap.get("history");
            for (Chat chat : chats) {
                Message msg;
                if ("user".equalsIgnoreCase(chat.getRole())) {
                    msg = new UserMessage(chat.getContent());
                } else if ("assistant".equalsIgnoreCase(chat.getRole())) {
                    msg = new AssistantMessage(chat.getContent());
                } else {
                    continue; // ignore unsupported roles
                }
                messages.add(msg);
            }
        }

        // Cache in memory store for faster access next time
        this.chatMemoryStore.put(conversationId, messages);

        return messages;
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        Assert.hasText(conversationId, "conversationId cannot be null or empty");
        Assert.notNull(messages, "messages cannot be null");
        Assert.noNullElements(messages, "messages cannot contain null elements");
        this.chatMemoryStore.put(conversationId, messages);
    }

    @Override
    public void deleteByConversationId(String conversationId) {
        Assert.hasText(conversationId, "conversationId cannot be null or empty");
        this.chatMemoryStore.remove(conversationId);
    }

}