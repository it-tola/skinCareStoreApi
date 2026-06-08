package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.RegisterRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.AuthResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.LoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpVerifyRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest);

    void sendOtp(OtpRequest otpRequest);

    void verifyOtp(OtpVerifyRequest otpVerifyRequest);
}
