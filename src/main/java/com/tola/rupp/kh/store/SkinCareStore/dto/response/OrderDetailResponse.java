package com.tola.rupp.kh.store.SkinCareStore.dto.response;

import com.tola.rupp.kh.store.SkinCareStore.common.enums.OrderStatus;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.AuthResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderDetailResponse(
        UUID orderId,
        String orderNumber,
        LocalDateTime orderDate,
        OrderStatus orderStatus,
        BigDecimal totalAmount,
        AuthResponse authResponse,
        List<OrderItemResponse> items,
        PaymentResponse payment
) {}