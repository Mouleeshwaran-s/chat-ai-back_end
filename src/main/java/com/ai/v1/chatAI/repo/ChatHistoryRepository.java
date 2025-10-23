package com.ai.v1.chatAI.repo;

import com.ai.v1.chatAI.DAO.ChatHistory;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface ChatHistoryRepository extends ReactiveCrudRepository<ChatHistory, String> {

    Flux<ChatHistory> findByUuid(String uuid); 
    
    // Get all chat history by uuid with descending order of timestamp (latest first)
    Flux<ChatHistory> findByUuidOrderByDateTimeDesc(String uuid);
    
}
