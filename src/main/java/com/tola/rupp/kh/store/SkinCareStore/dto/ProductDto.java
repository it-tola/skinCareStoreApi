package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class ProductDto {

    private UUID id;
    private String slug;
    private String name;
    private String description;
    private BigDecimal importPrice;
    private BigDecimal salePrice;
    private UUID brandId;
    private String brandName;
    private UUID categoryId;
    private String categoryName;
    private Boolean isDeleted;
    private LocalDate createdDate;
    private LocalDate updatedAt;

}
