package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.GoogleLoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.RegisterRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.AuthResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.LoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpVerifyRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuthService {
    AuthResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest ,String ip);

    String sendOtp(OtpRequest otpRequest);

    void verifyOtp(OtpVerifyRequest otpVerifyRequest);

    AuthResponse loginGoogle(GoogleLoginRequest request);

    Page<AuthResponse> handleGetAllUser(Pageable pageable);
}
