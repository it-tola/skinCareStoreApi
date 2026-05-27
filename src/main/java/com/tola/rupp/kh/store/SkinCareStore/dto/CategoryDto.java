package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto {
    private UUID id;
    private String name;
    private String slug;
    private String description;
    private Boolean isActive;
    private LocalDate createdAt;
    private LocalDate updatedAt;
};
