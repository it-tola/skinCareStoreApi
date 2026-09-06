package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.response.MessageResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.SendMessageRequest;

public interface ChatService {

    MessageResponse sendMessage(SendMessageRequest request);
}
