package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import com.tola.rupp.kh.store.SkinCareStore.dto.EncryptedPayloadDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EncryptedRequestDto {
    private EncryptedPayloadDto payload;
}

