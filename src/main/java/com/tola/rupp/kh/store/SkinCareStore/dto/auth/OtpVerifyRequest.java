package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OtpVerifyRequest {
    @NotBlank
    private String phoneNumber;

    @NotBlank
    private String code;

    private String deviceName;
}
