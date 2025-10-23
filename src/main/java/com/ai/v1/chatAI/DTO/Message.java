package com.ai.v1.chatAI.DTO;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    private String session_id;
    private String request_id;
    private String uuid;
    private String role;
    private String content;
    private Boolean isText;
    private Boolean isImage;
    private LocalDateTime date_time;
}
