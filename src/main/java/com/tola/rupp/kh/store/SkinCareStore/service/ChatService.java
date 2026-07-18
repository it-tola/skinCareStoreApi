package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.MessageResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.SendMessageRequest;

public interface ChatService {
    MessageResponse sendMessage(SendMessageRequest request);
}
