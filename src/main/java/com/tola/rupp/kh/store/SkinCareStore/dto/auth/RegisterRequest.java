package com.tola.rupp.kh.store.SkinCareStore.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data

public class RegisterRequest {

    @Email
    private String email;
    @NotBlank
    private String phoneNumber;

    @NotBlank
    private String password;

    private String firstName;

    private String lastName;

    private String role;

    private String gender;

}
