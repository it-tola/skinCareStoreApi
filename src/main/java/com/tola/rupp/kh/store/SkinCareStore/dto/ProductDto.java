package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ProductDto {

    private UUID id;
    private String name;
    private String description;
    private String barcode;
    private Integer availableStock;
    private BigDecimal salePrice;
    private BigDecimal discountPrice;

    private UUID brandId;
    private String brandName;

    private List<UUID> colourIds;
    private List<String> colourNames;

    private UUID categoryId;
    private String categoryName;

    private Boolean isActive;
    private String thumbnail;

    private LocalDate createdDate;
    private LocalDate updatedAt;
}
