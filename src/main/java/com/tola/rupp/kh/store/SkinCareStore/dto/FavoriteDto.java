package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteDto {

    private UUID id;

    private String ProductName;
    private String productDescription;
    private UUID productId;
    private BigDecimal productPrice;
    private Integer availableStock;
    private BigDecimal salePrice;
    private BigDecimal discountPrice;

    private UUID userId;
}
