package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.*;
import com.tola.rupp.kh.store.SkinCareStore.service.SupportChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("chat")
@RequiredArgsConstructor
public class ChatController {

    private final SupportChatService supportChatService;

    /*
       USER SEND MESSAGE
       POST /chat/message
       User is detected from JWT
    */
    @PostMapping("/message")
    public ResponseEntity<SingleResponse<SupportMessageResponse>> sendUserMessage(@RequestBody SendSupportMessageRequest request) {
        return ResponseEntity
                .ok(SingleResponse.success("chat successfully", supportChatService.sendUserMessage(request)));
    }

    /*
       ADMIN REPLY MESSAGE
       POST /chat/admin/reply
       Admin is detected from JWT
    */
    @PostMapping("/admin/reply")
    public ResponseEntity<SingleResponse<SupportMessageResponse>> sendAdminReply(@RequestBody SendSupportMessageRequest request) {
        return ResponseEntity
                .ok(SingleResponse.success("Reply successfully", supportChatService.sendAdminReply(request)));
    }

    /*
       ADMIN GET OPEN QUEUE
       GET /chat/admin/queue
    */
    @GetMapping("/admin/queue")
    public ResponseEntity<SingleResponse<List<SupportConversationResponse>>> getOpenQueue() {
        return ResponseEntity
                .ok(SingleResponse.success("View Chat successfully", supportChatService.getOpenQueue()));
    }

    /*
       ADMIN GET HIS OWN CLAIMED CHAT
       GET /chat/admin/my-tickets
    */
    @GetMapping("/admin/my-tickets")
    public ResponseEntity<SingleResponse<List<SupportConversationResponse>>> getMyTickets() {
        return ResponseEntity
                .ok(SingleResponse.success("My ticket successfully", supportChatService.getMyClaimedTickets()));
    }

    /*
       BUYER: GET MY ACTIVE CONVERSATION
       GET /chat/my-conversation
    */
    @GetMapping("/my-conversation")
    public ResponseEntity<SingleResponse<SupportConversationResponse>> getMyConversation() {
        return ResponseEntity
                .ok(SingleResponse.success("Conversation retrieved successfully", supportChatService.getMyConversation()));
    }

    /*
       GET MESSAGE HISTORY FOR ONE CONVERSATION
       GET /chat/{conversationId}/messages
       Buyer can view their own; admin can view any
    */
    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<SingleResponse<List<SupportMessageResponse>>> getMessages(@PathVariable UUID conversationId) {
        return ResponseEntity
                .ok(SingleResponse.success("Messages retrieved successfully", supportChatService.getMessages(conversationId)));
    }
}