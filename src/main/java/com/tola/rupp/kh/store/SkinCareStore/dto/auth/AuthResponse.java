package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import com.tola.rupp.kh.store.SkinCareStore.common.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class AuthResponse {
    private UUID userId;
    private String email;
    private String phoneNumber;
    private Role role;
    private String accessToken;
    private String refreshToken;
}
