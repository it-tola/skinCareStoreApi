package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OtpRequest {

    @NotBlank
    @JsonAlias({"phoneNumber", "phone", "phone_number", "email", "username", "login"})
    private String phoneNumber;
}
