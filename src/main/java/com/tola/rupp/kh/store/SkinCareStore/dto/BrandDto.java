package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class BrandDto {
    private UUID id;
    private String name;
    private String slug;
    private String description;
    private Boolean isDeleted;
    private LocalDate  createdAt;
    private LocalDate updatedAt;
}
