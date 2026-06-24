package com.tola.rupp.kh.store.SkinCareStore.dto;

import java.math.BigDecimal;

public record BaKongDto(
        BigDecimal amount,
        String transactionId,
        String email,
        String userName,
        String currency
) {
}