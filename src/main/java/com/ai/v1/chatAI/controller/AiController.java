package com.ai.v1.chatAI.controller;

import com.ai.v1.chatAI.DAO.Chat;
import com.ai.v1.chatAI.DTO.Message;
import com.ai.v1.chatAI.security.JwtTokenProvider;
import com.ai.v1.chatAI.service.AiService;
import com.ai.v1.chatAI.service.ChatService;
import com.ai.v1.chatAI.util.SnowflakeIdGenerator;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class AiController {

    private static final Logger logger = LoggerFactory.getLogger(AiController.class);

    @Autowired
    private AiService aiService;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    @Autowired
    private ChatService chatService;
    @Autowired
    private SnowflakeIdGenerator snowflakeIdGenerator;

    // @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    // public Flux<String> streamResponse(@RequestBody Message message, @RequestHeader("Authorization") String authHeader) {
    //     logger.info("Received request at /api/chat/stream");
    //     logger.debug("Message payload: {}", message.toString());
    //     String token = authHeader.replace("Bearer ", "");

    //     // Get claims from token
    //     Claims claims = jwtTokenProvider.getClaims(token);

    //     String username = claims.getSubject();
    //     System.err.println(username);

    //     if (message == null) {
    //         logger.warn("Message is null!");
    //     } else {
    //         logger.info("Message role: {}", message.getRole());
    //         logger.info("Message content: {}", message.getContent());
    //     }

    //     Flux<String> responseStream = aiService.streamChat(message,authHeader);

    //     StringBuilder fullResponse = new StringBuilder();

    //     return responseStream
    //             .doOnNext(chunk -> {
    //                 logger.debug("Emitted chunk: {}", chunk);
    //                 fullResponse.append(chunk); // accumulate all chunks
    //             })
    //             .doOnComplete(() -> {
    //                 String finalResponse = fullResponse.toString();
    //                 logger.info("Final full response ready to save: {}", finalResponse);

    //                 // Save asynchronously, but trigger execution
    //                 chatService.saveChat(new Chat(
    //                         message.getSession_id(),
    //                         String.valueOf(snowflakeIdGenerator.nextId()),
    //                         username,
    //                         "assistant",
    //                         finalResponse,
    //                         message.getIsText(),
    //                         message.getIsImage(),
    //                         message.getDate_time()
    //                 )).subscribe(saved -> logger.info("Chat saved: {}", saved),
    //                         err -> logger.error("Failed to save chat", err));
    //             })
    //             .doOnError(error -> logger.error("Error during stream: ", error));
    // }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamResponse(@RequestBody Message message,
                                       @RequestHeader("Authorization") String authHeader) {
        logger.info("Received request at /api/chat/stream");

        if (message == null) {
            logger.warn("Message payload is null!");
            return Flux.error(new IllegalArgumentException("Message cannot be null"));
        }

        try {
            String token = authHeader.replace("Bearer ", "");
            Claims claims = jwtTokenProvider.getClaims(token);
            String username = claims.getSubject();
            logger.info("Streaming response for user: {}", username);

            logger.debug("Message role: {}", message.getRole());
            logger.debug("Message content: {}", message.getContent());

            // Delegate to service (handles streaming + saving)
            return aiService.streamChat(message, authHeader);

        } catch (Exception e) {
            logger.error("Invalid token or request", e);
            return Flux.error(new RuntimeException("Unauthorized request"));
        }
    }

}
