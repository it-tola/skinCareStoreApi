package com.tola.rupp.kh.store.SkinCareStore.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class SendMessageRequest {

    private UUID receiverId;

    private UUID productId;

    private String message;

}