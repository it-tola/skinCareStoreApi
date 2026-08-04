package com.tola.rupp.kh.store.SkinCareStore.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class SendSupportMessageRequest {

    private UUID conversationId;

    private String message;
}