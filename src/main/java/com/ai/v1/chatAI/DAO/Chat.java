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
@Table("tbl_chat") // Use R2DBC @Table annotation
public class Chat {

    @Column("session_id")
    private String sessionId;

    @Id
    @Column("request_id")
    private String requestId;

    @Column("uuid")
    private String uuid;

    @Column("role")
    private String role;

    @Column("content")
    private String content;

    @Column("is_text")
    private Boolean isText;

    @Column("is_image")
    private Boolean isImage;

    @Column("date_time")
    private LocalDateTime dateTime;
}
