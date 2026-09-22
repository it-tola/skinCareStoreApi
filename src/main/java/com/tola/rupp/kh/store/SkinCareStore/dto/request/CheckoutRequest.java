package com.tola.rupp.kh.store.SkinCareStore.dto.request;

import jakarta.validation.constraints.NotBlank;

/** Sent by YOUR frontend to YOUR backend. Note: no amount, the server reads it from the order. */
public record CheckoutRequest(
        @NotBlank String orderId,
        String paymentOption) {   // optional: "", "abapay_khqr", "cards", "alipay", "wechat", ...
}

