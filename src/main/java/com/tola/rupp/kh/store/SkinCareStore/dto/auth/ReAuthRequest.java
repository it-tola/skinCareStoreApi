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
public class ReAuthRequest {

    @NotBlank(message = "Password is required for re-authentication")
    private String password;
}

