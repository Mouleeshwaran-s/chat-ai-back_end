package com.ai.v1.chatAI.repo;

import com.ai.v1.chatAI.DAO.UserRole;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface UserRoleRepository extends ReactiveCrudRepository<UserRole, Long> {
    Flux<UserRole> findAllByUserId(Long userId);
}
