package com.tola.rupp.kh.store.SkinCareStore.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BaKongDto(
        UUID orderId,
        BigDecimal amount,
        String transactionId,
        String email,
        String userName,
        String currency,
        String payMethod
) {}