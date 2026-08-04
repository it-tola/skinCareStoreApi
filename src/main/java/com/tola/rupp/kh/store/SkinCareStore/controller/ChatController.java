package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.*;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.ChatRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.SendSupportMessageRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.response.ChatResponse;
import com.tola.rupp.kh.store.SkinCareStore.service.LlamaService;
import com.tola.rupp.kh.store.SkinCareStore.service.SupportChatService;
import com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl.ProductContextService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("chat")
@RequiredArgsConstructor
public class ChatController {

    private final SupportChatService supportChatService;
    private final LlamaService llamaService;
    private final ProductContextService buildContext;

    @PostMapping("/message")
    public ResponseEntity<SingleResponse<SupportMessageResponse>> sendUserMessage(@RequestBody SendSupportMessageRequest request) {
        return ResponseEntity
                .ok(SingleResponse.success("chat successfully", supportChatService.sendUserMessage(request)));
    }

    @PostMapping("/admin/reply")
    public ResponseEntity<SingleResponse<SupportMessageResponse>> sendAdminReply(@RequestBody SendSupportMessageRequest request) {
        return ResponseEntity
                .ok(SingleResponse.success("Reply successfully", supportChatService.sendAdminReply(request)));
    }

    @GetMapping("/admin/queue")
    public ResponseEntity<SingleResponse<List<ChatResponse.SupportConversationResponse>>> getOpenQueue() {
        return ResponseEntity
                .ok(SingleResponse.success("View Chat successfully", supportChatService.getOpenQueue()));
    }

    @GetMapping("/admin/my-tickets")
    public ResponseEntity<SingleResponse<List<ChatResponse.SupportConversationResponse>>> getMyTickets() {
        return ResponseEntity
                .ok(SingleResponse.success("My ticket successfully", supportChatService.getMyClaimedTickets()));
    }

    @GetMapping("/my-conversation")
    public ResponseEntity<SingleResponse<ChatResponse.SupportConversationResponse>> getMyConversation() {
        return ResponseEntity
                .ok(SingleResponse.success("Conversation retrieved successfully", supportChatService.getMyConversation()));
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<SingleResponse<List<SupportMessageResponse>>> getMessages(@PathVariable UUID conversationId) {
        return ResponseEntity
                .ok(SingleResponse.success("Messages retrieved successfully", supportChatService.getMessages(conversationId)));
    }

    @PostMapping("/ai")
    public Mono<ChatResponse> chat(@Valid @RequestBody ChatRequest req, Authentication authentication) {
        String authenticationName = authentication.getName();
        String context = buildContext.buildContext(req.message());
        return llamaService
                .chat(context, req.message(), authenticationName)
                .map(ChatResponse::new);
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@Valid @RequestBody ChatRequest req, Authentication authentication) {
        String authenticationName = authentication.getName();
        String context = buildContext.buildContext(req.message());
        return llamaService.chatStream(context, req.message(), authenticationName);
    }

    @GetMapping("/history/{sessionId}")
    public List<ChatDto> getHistory(@PathVariable UUID sessionId) {
        return llamaService.getMessagesBySessionId(sessionId);
    }
}