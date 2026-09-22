package com.tola.rupp.kh.store.SkinCareStore.dto.response;

public record PaymentStatusResponse(
        String tranId,
        String orderId,
        String orderStatus) {   // PENDING | PAID | UNKNOWN
}
