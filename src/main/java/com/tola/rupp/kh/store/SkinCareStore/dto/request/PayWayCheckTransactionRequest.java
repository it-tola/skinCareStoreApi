package com.tola.rupp.kh.store.SkinCareStore.dto.request;

public record PayWayCheckTransactionRequest(
        String reqTime,
        String merchantId,
        String tranId,
        String hash
) {
}