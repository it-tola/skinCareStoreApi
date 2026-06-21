package com.tola.rupp.kh.store.SkinCareStore.dto;

public record BaKongDto(
        Long amount,
        String transactionId,
        String email,
        String userName
) {
}