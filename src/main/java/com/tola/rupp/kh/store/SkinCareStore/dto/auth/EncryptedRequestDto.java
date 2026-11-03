package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.EncryptedPayloadDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class EncryptedRequestDto {
    private EncryptedPayloadDto payload;
}

