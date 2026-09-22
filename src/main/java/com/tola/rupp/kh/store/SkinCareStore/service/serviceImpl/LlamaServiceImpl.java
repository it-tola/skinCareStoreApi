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
import com.tola.rupp.kh.store.SkinCareStore.config.property.LlamaProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.ChatDto;
import com.tola.rupp.kh.store.SkinCareStore.service.LlamaService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LlamaServiceImpl implements LlamaService {

    private static final int MAX_HISTORY_MESSAGES = 20;
    private static final String LLM_KEEP_ALIVE = "30m";

    private static final String ROLE_USER = "USER";
    private static final String ROLE_AI = "AI";
    private static final String AI_OFFLINE_MESSAGE = "Our AI beauty assistant is currently unavailable. Please check back later or contact customer support.";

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

    /**
     * Light warmup on startup. If Ollama is not reachable (e.g. Render environment without local Ollama),
     * it logs a brief info notice and continues smoothly without dumping a giant stack trace.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void warmUpLlm() {
        if (!llamaProperties.isEnabled()) {
            log.info("LLM is disabled in configuration. Skipping warmup.");
            return;
        }

        Map<String, Object> warmupBody = Map.of(
                "model", llamaProperties.getModel(),
                "messages", List.of(Map.of("role", "user", "content", "hi")),
                "stream", false,
                "keep_alive", LLM_KEEP_ALIVE
        );

        llamaWebClient.post()
                .uri("/api/chat")
                .bodyValue(warmupBody)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(llamaProperties.getTimeout())
                .doOnSuccess(r -> log.info("LLM warmup completed successfully"))
                .onErrorResume(e -> {
                    log.warn("LLM service is currently offline or unreachable ({}: {}). Startup will proceed.",
                            e.getClass().getSimpleName(), e.getMessage());
                    return Mono.empty();
                })
                .subscribe();
    }

    @Override
    public Mono<String> chat(String context, String userMessage, String phoneNumber) {
        if (!llamaProperties.isEnabled()) {
            return Mono.just(AI_OFFLINE_MESSAGE);
        }

        return findOrCreateSessionAndSaveUserMessage(userMessage, phoneNumber)
                .flatMap(session -> {
                    Map<String, Object> body = createRequestBody(context, session, false);
                    return llamaWebClient.post()
                            .uri("/api/chat")
                            .bodyValue(body)
                            .retrieve()
                            .onStatus(HttpStatusCode::isError, response ->
                                    response.bodyToMono(String.class)
                                            .map(error -> new ResponseStatusException(response.statusCode(), error)))
                            .bodyToMono(String.class)
                            .timeout(llamaProperties.getTimeout())
                            .map(this::extractContent)
                            .flatMap(reply -> saveMessageAsync(session, ROLE_AI, reply).thenReturn(reply));
                })
                .onErrorResume(WebClientRequestException.class, e -> {
                    log.error("Failed to reach Ollama server: {}", e.getMessage());
                    return Mono.just(AI_OFFLINE_MESSAGE);
                })
                .onErrorMap(e -> !(e instanceof ResponseStatusException),
                        e -> new ResponseStatusException(HttpStatus.BAD_GATEWAY, "LLM unreachable", e)
                );
    }

    @Override
    public Flux<String> chatStream(String context, String userMessage, String phoneNumber) {
        if (!llamaProperties.isEnabled()) {
            return Flux.just(AI_OFFLINE_MESSAGE);
        }

        StringBuilder aiAnswer = new StringBuilder();

        return findOrCreateSessionAndSaveUserMessage(userMessage, phoneNumber)
                .flatMapMany(session -> {
                    Map<String, Object> body = createRequestBody(context, session, true);
                    return llamaWebClient.post()
                            .uri("/api/chat")
                            .bodyValue(body)
                            .retrieve()
                            .bodyToFlux(String.class)
                            .timeout(llamaProperties.getTimeout())
                            .map(this::extractStreamContent)
                            .filter(text -> !text.isBlank())
                            .doOnNext(aiAnswer::append)
                            .concatWith(Mono.defer(() ->
                                    saveMessageAsync(session, ROLE_AI, aiAnswer.toString()).then(Mono.empty())
                            ))
                            .doOnError(e -> {
                                if (!aiAnswer.isEmpty()) {
                                    saveMessageAsync(session, ROLE_AI, aiAnswer.toString()).subscribe();
                                }
                                log.error("LLM stream failed for session {}: {}", session.getId(), e.getMessage());
                            });
                })
                .onErrorResume(WebClientRequestException.class, e -> Flux.just(AI_OFFLINE_MESSAGE))
                .onErrorMap(e -> !(e instanceof ResponseStatusException),
                        e -> new ResponseStatusException(HttpStatus.BAD_GATEWAY, "LLM unreachable", e)
                );
    }

    private Mono<ChatSession> findOrCreateSessionAndSaveUserMessage(String message, String identifier) {
        return Mono.fromCallable(() -> {
                    User user = userRepository.findByPhoneNumber(identifier)
                            .or(() -> userRepository.findByEmail(identifier))
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + identifier));

                    ChatSession session = chatSessionRepository
                            .findFirstByUser_IdAndIsActiveTrueOrderByCreatedAtDesc(user.getId())
                            .orElseGet(() -> {
                                ChatSession newSession = new ChatSession();
                                newSession.setUser(user);
                                newSession.setIsActive(true);
                                newSession.setTitle(message.length() > 50 ? message.substring(0, 50) : message);
                                return chatSessionRepository.save(newSession);
                            });

                    saveMessage(session, ROLE_USER, message);
                    return session;
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    @SuppressWarnings("SameParameterValue")
    private Mono<Void> saveMessageAsync(ChatSession session, String role, String message) {
        return Mono.fromRunnable(() -> saveMessage(session, role, message))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    private Map<String, Object> createRequestBody(String context, ChatSession session, boolean stream) {
        List<ChatMessage> history = chatMessageRepository
                .findByChatSession_IdOrderByCreatedAtAsc(session.getId());

        int fromIndex = Math.max(0, history.size() - MAX_HISTORY_MESSAGES);
        List<ChatMessage> recentHistory = history.subList(fromIndex, history.size());

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", buildSystemPrompt(context)));

        for (ChatMessage m : recentHistory) {
            String role = ROLE_USER.equalsIgnoreCase(m.getRole()) ? "user" : "assistant";
            messages.add(Map.of("role", role, "content", m.getMessage()));
        }

        return Map.of(
                "model", llamaProperties.getModel(),
                "messages", messages,
                "stream", stream,
                "keep_alive", LLM_KEEP_ALIVE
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