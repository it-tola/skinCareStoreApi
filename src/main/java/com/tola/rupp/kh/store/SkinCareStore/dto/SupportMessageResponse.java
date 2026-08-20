package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class SupportMessageResponse {

    private UUID messageId;
    private UUID conversationId;
    private UUID senderId;
    private String senderName;
    private boolean senderIsAdmin;
    private String message;
    private Boolean isRead;
    private LocalDateTime createdAt;
}