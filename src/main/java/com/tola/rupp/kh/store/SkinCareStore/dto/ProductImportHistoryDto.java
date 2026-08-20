package com.tola.rupp.kh.store.SkinCareStore.dto;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.Product;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.Supplier;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductImportHistoryDto {

    private UUID id;
    private Integer stockQuantity;
    private BigDecimal importPrice;

    private UUID productId;
    private String productName;

    private UUID supplierId;
    private String supplierName;
    private Byte supplierGender;
    private String supplierPhoneNumber;

    private Boolean isActive;

    private LocalDate createdAt;
    private LocalDate updatedAt;
}
