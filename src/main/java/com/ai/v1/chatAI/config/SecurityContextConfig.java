package com.ai.v1.chatAI.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;

@Configuration
public class SecurityContextConfig {

    @Bean
    public SecurityContextHolderStrategy securityContextHolderStrategy() {
        // Enables context to propagate across threads (including reactive threads)
        SecurityContextHolder.setStrategyName(SecurityContextHolder.MODE_INHERITABLETHREADLOCAL);
        return SecurityContextHolder.getContextHolderStrategy();
    }
}
