package com.tola.rupp.kh.store.SkinCareStore.dto.request;

import lombok.Data;

@Data
public class GoogleLoginRequest {

    private String token;
    private String credential;

    public String getToken() {
        if (token != null && !token.isBlank()) {
            return token;
        }
        return credential;
    }
}
