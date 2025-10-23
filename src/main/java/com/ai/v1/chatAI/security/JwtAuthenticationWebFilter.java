package com.ai.v1.chatAI.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationWebFilter implements WebFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationWebFilter.class);

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ReactiveUserDetailsService reactiveUserDetailsService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        logger.debug("Authorization Header: {}", authHeader);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            logger.debug("Extracted JWT Token: {}", token);

            if (!jwtTokenProvider.validateToken(token)) {
                logger.warn("Invalid JWT Token received.");
                return chain.filter(exchange);
            }

            String username = jwtTokenProvider.getUsername(token);
            logger.debug("Extracted Username from Token: {}", username);

            return reactiveUserDetailsService.findByUsername(username)
                    .map(userDetails -> {
                        logger.debug("Loaded UserDetails: {}", userDetails.getUsername());
                        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                        SecurityContext context = new SecurityContextImpl(authentication);
                        return context;
                    })
                    .flatMap(securityContext -> chain.filter(exchange)
                            .contextWrite(
                                    ReactiveSecurityContextHolder.withSecurityContext(Mono.just(securityContext))));
        }

        // If no auth header or invalid, continue without security context
        return chain.filter(exchange);
    }
}
