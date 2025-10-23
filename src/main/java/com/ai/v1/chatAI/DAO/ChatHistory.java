package com.ai.v1.chatAI.DAO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("tbl_chat_history")
public class ChatHistory {

    @Id
    @Column("session_id")
    private String sessionId;

    @Column("uuid")
    private String uuid;

    @Column("title")
    private String title;

    @Column("date_time")
    private LocalDateTime dateTime;
}
