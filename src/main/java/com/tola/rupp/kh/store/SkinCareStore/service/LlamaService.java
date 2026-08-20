package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.ChatDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

public interface LlamaService {

    Mono<String> chat(String context, String userMessage, String phoneNumber);

    Flux<String> chatStream(String context, String userMessage, String phoneNumber);

    List<ChatDto> getMessagesBySessionId(UUID sessionId);
}