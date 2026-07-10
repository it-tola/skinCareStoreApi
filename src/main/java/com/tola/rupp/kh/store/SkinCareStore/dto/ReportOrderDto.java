package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportOrderDto {

    private UUID orderId;
    private String orderNumber;

    private UUID productId;
    private String productName;
    private String imageUrl;

    private Integer quantity;
    private BigDecimal totalPrice;

    private String orderStatus;
    private String paymentStatus;

    private UUID paymentMethodId;
    private String paymentMethodName;

    private UUID userId;
    private String username;

    private LocalDateTime orderDate;
}