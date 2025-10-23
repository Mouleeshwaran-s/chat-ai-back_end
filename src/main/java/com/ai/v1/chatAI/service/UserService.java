package com.ai.v1.chatAI.service;

import com.ai.v1.chatAI.DAO.User;
import com.ai.v1.chatAI.repo.UserRepository;
import com.ai.v1.chatAI.security.JwtTokenProvider;

import io.jsonwebtoken.Claims;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // Fully reactive: returns Flux<User>
    public Flux<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Mono<User> getUserByEmail(String authHeader) {
        String token = authHeader.replace("Bearer ", "");

        // Get claims from token
        Claims claims = jwtTokenProvider.getClaims(token);

        String username = claims.getSubject();
        return userRepository.findByEmail(username);
    }

    public Mono<Map<String, String>> getUserNameByEmail(String authHeader) {
        String token = authHeader.replace("Bearer ", "");

        // Get claims from token
        Claims claims = jwtTokenProvider.getClaims(token);

        String username = claims.getSubject();
        return userRepository.findByEmail(username)
                .map(user -> {
                    Map<String, String> response = new HashMap<>();
                    response.put("username", user.getUsername());
                    return response;
                });
    }
}
