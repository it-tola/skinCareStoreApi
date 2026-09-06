package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class AddToCardDto {
    private UUID userId;
    private UUID productId;
    private Integer quantity;
    private LocalDate isActive;
}
