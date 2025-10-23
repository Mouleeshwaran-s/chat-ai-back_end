package com.ai.v1.chatAI.repo;

import com.ai.v1.chatAI.DAO.Chat;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ChatRepository extends ReactiveCrudRepository<Chat, String> {

    @Query("SELECT * FROM tbl_chat WHERE uuid = :uuid AND session_id = :sessionId ORDER BY date_time")
    Flux<Chat> findAllByUuidAndSessionId(@Param("uuid") String uuid, @Param("sessionId") String sessionId);

    @Query("SELECT * FROM tbl_chat WHERE uuid = :uuid ORDER BY date_time")
    Flux<Chat> findAllByUuid(@Param("uuid") String uuid);

    @Query("SELECT * FROM tbl_chat WHERE uuid = :uuid AND session_id = :sessionId ORDER BY date_time LIMIT :limit OFFSET :offset")
    Flux<Chat> findByUuidAndSessionIdPaged(@Param("uuid") String uuid, @Param("sessionId") String sessionId,
            @Param("limit") int limit, @Param("offset") int offset);

    Mono<Chat> findByRequestId(String requestId);
}