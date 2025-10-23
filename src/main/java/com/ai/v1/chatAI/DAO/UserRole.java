package com.ai.v1.chatAI.DAO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("user_roles")
public class UserRole {

    @Id
    private Long id; // Primary key is required for persistence

    @Column("user_id")
    private Long userId;

    @Column("role")
    private String role;
}
