package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import com.tola.rupp.kh.store.SkinCareStore.common.enums.OrderStatus;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PayWayCheckPaymentResponse(
        UUID orderId,
        String orderNumber,
        String tranId,
        PaymentStatus paymentStatus,
        OrderStatus orderStatus,
        BigDecimal amount,
        String currency,
        String apv,
        LocalDateTime paidAt,
        String message
) {
}

