package com.ai.v1.chatAI.security;

import com.ai.v1.chatAI.DAO.RefreshToken;
import com.ai.v1.chatAI.repo.RefreshTokenRepository;
import com.ai.v1.chatAI.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Value("${jwt.refresh.expiration-ms:604800000}") // default: 7 days
    private Long refreshTokenDurationMs;
//    @Value("${jwt.refresh.expiration-ms:120000}") // default: 2 minutes
//    private Long refreshTokenDurationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    // Create refresh token from username
    public Mono<RefreshToken> createRefreshToken(String email) {
        System.err.println("Create Called");
        return userRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                .flatMap(user -> deleteByUserId(user.getId())
                        .then(Mono.defer(() -> {
                            RefreshToken token = new RefreshToken();
                            token.setUserId(user.getId()); // Assuming user ID is used as token ID
                            token.setToken(UUID.randomUUID().toString());
                            token.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
                            System.out.println("Refresh Token: " + token.toString());
                            return refreshTokenRepository.save(token);
                        })));
    }

    // Check if token is expired
    public boolean isExpired(RefreshToken token) {
        System.out.println("Token Expire date: " + token.getExpiryDate() + " From Now: " + Instant.now());
        return token.getExpiryDate().isBefore(Instant.now());
    }

    // Find token
    public Mono<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .doOnNext(foundToken -> System.out.println("Find Token: " + token + " Result: " + foundToken))
                .switchIfEmpty(Mono.error(new RuntimeException("Refresh token not found")));
    }

    // Delete by token object
    public Mono<Void> delete(RefreshToken token) {
        return refreshTokenRepository.delete(token);
    }

    // Delete all refresh tokens for a user
    public Mono<Void> deleteByUserId(Long userId) {
        return refreshTokenRepository.deleteByUserId(userId);
    }
}
