package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import com.tola.rupp.kh.store.SkinCareStore.common.enums.PaymentMethod;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentResponse(
        UUID paymentId,
        BigDecimal paidAmount,
        PaymentStatus paymentStatus,
        String transactionReference,
        String gatewayTransactionId,
        String bakongMd5,
        String currency,
        LocalDateTime paidDate,
        PaymentMethod paymentMethod
) {}