package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OtpRequest {
    @NotBlank
    private String phoneNumber;
}
