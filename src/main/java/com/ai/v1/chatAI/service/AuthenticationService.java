package com.ai.v1.chatAI.service;

import com.ai.v1.chatAI.DAO.User;
import com.ai.v1.chatAI.DAO.UserRole;
import com.ai.v1.chatAI.DTO.LoginRequest;
import com.ai.v1.chatAI.DTO.LoginResponse;
import com.ai.v1.chatAI.DTO.RegisterRequest;
import com.ai.v1.chatAI.DTO.TokenRefreshRequest;
import com.ai.v1.chatAI.exception.RefreshTokenExpiredException;
import com.ai.v1.chatAI.exception.RefreshTokenNotFoundException;
import com.ai.v1.chatAI.repo.UserRepository;
import com.ai.v1.chatAI.repo.UserRoleRepository;
import com.ai.v1.chatAI.security.JwtTokenProvider;
import com.ai.v1.chatAI.security.RefreshTokenService;
import com.ai.v1.chatAI.util.SnowflakeIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
public class AuthenticationService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RefreshTokenService refreshTokenService;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;
    @Autowired
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);


    public AuthenticationService(R2dbcEntityTemplate r2dbcEntityTemplate) {
        this.r2dbcEntityTemplate = r2dbcEntityTemplate;
    }

    public Mono<ResponseEntity<?>> registerUser(RegisterRequest request) {
        return userRepository.existsByEmail(request.getEmail())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.just(ResponseEntity.badRequest()
                                .body("Email Id is already taken"));
                    }
                    Long id = snowflakeIdGenerator.nextId();
                    User newUser = new User();
                    newUser.setId(id);
                    newUser.setEmail(request.getEmail());
                    newUser.setUsername(request.getUsername());
                    newUser.setPassword(passwordEncoder.encode(request.getPassword()));

                    return r2dbcEntityTemplate.insert(User.class).using(newUser)
                            .flatMap(savedUser -> {
                                List<UserRole> roles = Stream.of("USER")
                                        .map(role -> new UserRole(null,
                                                savedUser.getId(),
                                                role))
                                        .toList();

                                // Save roles individually (in parallel or sequentially)
                                Map<String, String> res = new HashMap<>();
                                res.put("msg", "User registered successfully");
                                return userRoleRepository.saveAll(roles)
                                        .then(Mono.just(ResponseEntity.ok(
                                                res)));
                            });
                });
    }

    public Mono<ResponseEntity<?>> login(LoginRequest request) {
        return userRepository.findByEmail(request.getEmail())
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                .flatMap(user -> {
                    System.out.println("Raw: " + request.getPassword());
                    System.out.println("Hash: " + user.getPassword());
                    System.out.println("Matches? " + passwordEncoder.matches(request.getPassword(), user.getPassword()));

                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body("Invalid username or password"));
                    }

                    // Fetch roles reactively
                    return userRoleRepository.findAllByUserId(user.getId())
                            .collectList()
                            .flatMap(userRoleList -> {
                                System.out.println("UserID " + userRoleList.get(0).getUserId());
                                System.out.println("UserRole " + userRoleList.get(0).getRole());
                                String token = jwtTokenProvider.generateToken(
                                        user.getEmail(),
                                        userRoleList // use list of UserRole here
                                );

                                return refreshTokenService.createRefreshToken(user.getEmail())
                                        .map(refreshToken -> ResponseEntity.ok(
                                                new LoginResponse(token, refreshToken.getToken())));
                            });
                })
                .onErrorResume(error -> {
                    System.out.println("Error? " + error.getMessage());
                    if (error.getMessage().equals("User not found")) {
                        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body("Invalid username or password"));
                    }
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("An error occurred: " + error.getMessage()));
                });
    }

    public Mono<ResponseEntity<LoginResponse>> refreshToken(TokenRefreshRequest request) {
        log.info("Refresh token request received");

        String requestRefreshToken = request.getRefreshToken();
        log.debug("Refresh Token received: {}", requestRefreshToken);

        return refreshTokenService.findByToken(requestRefreshToken)
                .switchIfEmpty(Mono.error(new RefreshTokenNotFoundException("Refresh token not found")))
                .flatMap(existingToken -> {
                    if (refreshTokenService.isExpired(existingToken)) {
                        return Mono.error(new RefreshTokenExpiredException("Refresh token expired"));
                    }

                    // Refresh token still valid → issue new access token only
                    return userRepository.findById(existingToken.getUserId())
                            .flatMap(user -> userRoleRepository.findAllByUserId(user.getId()).collectList()
                                    .map(userRoles -> {
                                        String newAccessToken = jwtTokenProvider.generateToken(
                                                user.getEmail(),
                                                userRoles
                                        );

                                        LoginResponse response = new LoginResponse();
                                        response.setToken(newAccessToken);
                                        response.setRefreshToken(existingToken.getToken()); // reuse existing refresh token
                                        response.setTokenType("Bearer");

                                        return ResponseEntity.ok(response);
                                    }));
                })
                .onErrorResume(error -> {
                    log.error("Error during token refresh: {}", error.getMessage());
                    if (error instanceof RefreshTokenNotFoundException) {
                        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(null));
                    } else if (error instanceof RefreshTokenExpiredException) {
                        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null));
                    }
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null));
                });
    }
}
