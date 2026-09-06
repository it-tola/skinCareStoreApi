package com.tola.rupp.kh.store.SkinCareStore.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EncryptedPayloadDto {

    private String key;
    private String iv;
    private String data;

}
