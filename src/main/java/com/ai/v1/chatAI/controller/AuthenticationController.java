package com.ai.v1.chatAI.controller;

import com.ai.v1.chatAI.DTO.*;
import com.ai.v1.chatAI.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    @Autowired
    private AuthenticationService authenticationService;

    @PostMapping("/register")
    public Mono<ResponseEntity<?>> registerUser(@RequestBody RegisterRequest request) {
        return authenticationService.registerUser(request);
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<?>> login(@RequestBody LoginRequest request) {
        return authenticationService.login(request);
    }

    @PostMapping("/refresh-token")
    public Mono<ResponseEntity<LoginResponse>> refreshToken(@Valid @RequestBody TokenRefreshRequest request) {
        return authenticationService.refreshToken(request);
    }

}
