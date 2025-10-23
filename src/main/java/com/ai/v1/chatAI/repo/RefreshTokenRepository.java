package com.ai.v1.chatAI.repo;

import com.ai.v1.chatAI.DAO.RefreshToken;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface RefreshTokenRepository extends ReactiveCrudRepository<RefreshToken, Long> {

    // ✅ Reactive return type
    Mono<RefreshToken> findByToken(String token);

    // ✅ Custom delete query in reactive form
    Mono<Void> deleteByUserId(@Param("userId") Long userId);
}
