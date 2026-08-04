package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.Mapper.ChatMessageMapper;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ChatMessageRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.ChatSessionRepository;
import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ChatMessage;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.ChatSession;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.config.LlamaProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.ChatDto;
import com.tola.rupp.kh.store.SkinCareStore.service.LlamaService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LlamaServiceImpl implements LlamaService {

    private static final Duration LLM_CALL_TIMEOUT = Duration.ofSeconds(200);

    private final WebClient llamaWebClient;
    private final LlamaProperties llamaProperties;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;
    private final ChatMessageMapper chatMessageMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private String buildSystemPrompt(String context) {
        return """
                You are a skincare store AI assistant.
                Rules:
                1. Only answer using provided product data.
                2. Never invent products.
                3. If product does not exist say:
                   "Sorry, I don't have that product."
                Product Data:
                %s
                """.formatted(context);
    }

    @Override
    public Mono<String> chat(String context, String userMessage, String phoneNumber) {
        Map<String, Object> body = createRequestBody(context, userMessage, false);

        return createSessionAndSaveUserMessage(userMessage, phoneNumber)
                .flatMap(session -> llamaWebClient.post()
                        .uri("/api/chat")
                        .bodyValue(body)
                        .retrieve()
                        .onStatus(HttpStatusCode::isError, response ->
                                response.bodyToMono(String.class)
                                        .map(error -> new ResponseStatusException(response.statusCode(), error)))
                        .bodyToMono(String.class)
                        .timeout(LLM_CALL_TIMEOUT)
                        .map(this::extractContent)
                        .flatMap(reply -> saveMessageAsync(session, "AI", reply).thenReturn(reply))
                )
                .onErrorMap(e -> !(e instanceof ResponseStatusException),
                        e -> new ResponseStatusException(HttpStatus.BAD_GATEWAY, "LLM unreachable", e)
                );
    }

    @Override
    public Flux<String> chatStream(String context, String userMessage, String phoneNumber) {
        Map<String, Object> body = createRequestBody(context, userMessage, true);
        StringBuilder aiAnswer = new StringBuilder();

        return createSessionAndSaveUserMessage(userMessage, phoneNumber)
                .flatMapMany(session -> llamaWebClient.post()
                        .uri("/api/chat")
                        .bodyValue(body)
                        .retrieve()
                        .bodyToFlux(String.class)
                        .timeout(LLM_CALL_TIMEOUT)
                        .map(this::extractStreamContent)
                        .filter(text -> !text.isBlank())
                        .doOnNext(aiAnswer::append)
                        .doOnComplete(() -> saveMessage(session, "AI", aiAnswer.toString()))
                        .doOnError(e -> {
                            if (!aiAnswer.isEmpty()) {
                                saveMessage(session, "AI", aiAnswer.toString());
                            }
                            log.error("LLM stream failed for session {}", session.getId(), e);
                        })
                )
                .onErrorMap(e -> !(e instanceof ResponseStatusException),
                        e -> new ResponseStatusException(HttpStatus.BAD_GATEWAY, "LLM unreachable", e)
                );
    }

    private Mono<ChatSession> createSessionAndSaveUserMessage(String message, String identifier) {
        return Mono.fromCallable(() -> {
                    ChatSession session = createSession(message, identifier);
                    saveMessage(session, "USER", message);
                    return session;
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<Void> saveMessageAsync(ChatSession session, String role, String message) {
        return Mono.fromRunnable(() -> saveMessage(session, role, message))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    private ChatSession createSession(String message, String identifier) {
        User user = userRepository.findByPhoneNumber(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + identifier));

        ChatSession session = new ChatSession();
        session.setUser(user);
        session.setIsActive(true);
        session.setTitle(message.length() > 50 ? message.substring(0, 50) : message);

        return chatSessionRepository.save(session);
    }

    private Map<String, Object> createRequestBody(String context, String message, boolean stream) {
        return Map.of(
                "model", llamaProperties.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", buildSystemPrompt(context)),
                        Map.of("role", "user", "content", message)
                ),
                "stream", stream
        );
    }

    private void saveMessage(ChatSession session, String role, String message) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setChatSession(session);
        chatMessage.setRole(role);
        chatMessage.setIsActive(true);
        chatMessage.setMessage(message);
        chatMessageRepository.save(chatMessage);
    }

    private String extractContent(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            return node.path("message").path("content").asText();
        } catch (Exception e) {
            throw new RuntimeException("Cannot parse llama response", e);
        }
    }

    private String extractStreamContent(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            if (node.path("done").asBoolean()) {
                return "";
            }
            return node.path("message").path("content").asText();
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatDto> getMessagesBySessionId(UUID sessionId) {
        List<ChatMessage> messages =
                chatMessageRepository.findByChatSession_IdOrderByCreatedAtAsc(sessionId);
        return chatMessageMapper.toDtoList(messages);
    }
}