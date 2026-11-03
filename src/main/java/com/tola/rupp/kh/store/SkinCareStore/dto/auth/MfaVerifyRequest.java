package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MfaVerifyRequest {

    @NotBlank(message = "MFA session token is required")
    private String mfaSessionToken;

    @NotBlank(message = "Verification code is required")
    private String code;

    private String deviceName;
}

