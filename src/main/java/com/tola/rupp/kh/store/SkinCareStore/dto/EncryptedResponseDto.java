package com.tola.rupp.kh.store.SkinCareStore.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EncryptedResponseDto {

    @JsonProperty("isEncrypted")
    @Builder.Default
    private boolean isEncrypted = true;

    private String iv;

    private String data;
}
