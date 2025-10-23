package com.ai.v1.chatAI.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatTitleRequest {
    private String sessionId;
    private List<ChatMessage> messages;
}
