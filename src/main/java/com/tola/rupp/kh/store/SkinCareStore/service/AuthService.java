package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.GoogleLoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.RegisterRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.AuthResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.LoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpVerifyRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest);

    String sendOtp(OtpRequest otpRequest);

    void verifyOtp(OtpVerifyRequest otpVerifyRequest);

    AuthResponse loginGoogle(GoogleLoginRequest request);
}
