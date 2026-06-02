package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ColourDto {

    private UUID id;
    private String name;
    private LocalDate createdAt;
    private LocalDate updatedAt;
    private Boolean isActive;

}
