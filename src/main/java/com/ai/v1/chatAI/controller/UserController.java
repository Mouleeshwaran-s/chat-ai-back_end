package com.ai.v1.chatAI.controller;

import com.ai.v1.chatAI.DAO.User;
import com.ai.v1.chatAI.service.UserService;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/users")
// @CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Flux<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/me")
    public Mono<User> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        return userService.getUserByEmail(authHeader);
    }

    @GetMapping("/getName")
    public Mono<Map<String, String>> getUserName(@RequestHeader("Authorization") String authHeader) {
        return userService.getUserNameByEmail(authHeader);
    }
}
