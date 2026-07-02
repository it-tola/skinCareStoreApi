package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.swing.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardItemsDto{
    private UUID id;
    private UUID cartId;
    private Integer quantity;
    private LocalDate createdAt;
    private LocalDate updatedAt;
    private Integer availableStock;
    private Boolean isActive;
    private UUID productId;
    private String productName;
    private BigDecimal salePrice;
    private String thumbnail;
    private String userId;
    private String productDescription;
}
