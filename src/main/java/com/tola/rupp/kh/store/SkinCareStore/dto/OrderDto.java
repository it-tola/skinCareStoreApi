package com.tola.rupp.kh.store.SkinCareStore.dto;

import com.tola.rupp.kh.store.SkinCareStore.common.enums.OrderStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {

    private UUID id;

    private LocalDate createdAt;

    private LocalDate updatedAt;

    private Boolean isActive;

    private String orderNumber;

    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;

    private UUID userId;

    private List<OrderItemDto> orderItems;
}
