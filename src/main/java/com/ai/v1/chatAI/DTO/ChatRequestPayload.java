package com.ai.v1.chatAI.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ChatRequestPayload {
    private String model;
    private List<ChatMessage> messages;
    private boolean stream;
    private int max_tokens;
    private double temperature;
}
