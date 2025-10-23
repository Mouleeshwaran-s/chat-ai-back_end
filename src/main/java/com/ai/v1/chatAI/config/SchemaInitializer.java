package com.ai.v1.chatAI.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.util.StreamUtils;

import java.nio.charset.StandardCharsets;

@Configuration
public class SchemaInitializer {

    @Value("classpath:schema.sql")
    private Resource schemaScript;

    @Bean
    public ApplicationRunner initializeSchema(DatabaseClient databaseClient) {
        return args -> {
            String sql = StreamUtils.copyToString(schemaScript.getInputStream(), StandardCharsets.UTF_8);
            for (String statement : sql.split(";")) {
                if (!statement.trim().isEmpty()) {
                    databaseClient.sql(statement).then().subscribe();
                }
            }
        };
    }
}
