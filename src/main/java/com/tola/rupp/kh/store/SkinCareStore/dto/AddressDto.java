package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
public class AddressDto {
    private UUID id;
    private String address;
    private LocalDate createdAt;
    private LocalDate uppdatedAt;
    private UUID userId;
}
