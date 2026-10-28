package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.Role;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

    private UUID id;

    private UUID userId;

    private String email;

    private String phoneNumber;

    private String firstName;

    private String lastName;

    private String avatar;

    private String provider;

    private Role role;

    private String accessToken;

    private String refreshToken;

    private UserStatus status;

    public UUID getId() {
        return id != null ? id : userId;
    }
}
