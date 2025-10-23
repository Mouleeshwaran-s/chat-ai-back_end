package com.ai.v1.chatAI.DAO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("refresh_tokens")
public class RefreshToken {

    @Id
    @Column("id")
    private Long id;

    @Column("token")
    private String token;

    @Column("user_id") // Manual foreign key reference
    private Long userId;

    @Column("expiry_date")
    private Instant expiryDate;
}
