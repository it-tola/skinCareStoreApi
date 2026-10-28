package com.tola.rupp.kh.store.SkinCareStore.service;

import com.tola.rupp.kh.store.SkinCareStore.dto.auth.*;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.GoogleLoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface AuthService {
    AuthResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest, String ip, HttpServletRequest request, HttpServletResponse response);

    default AuthResponse login(LoginRequest loginRequest, String ip) {
        return login(loginRequest, ip, null, null);
    }

    AuthResponse getCurrentUser(Authentication authentication);

    String sendOtp(OtpRequest otpRequest);

    void verifyOtp(OtpVerifyRequest otpVerifyRequest);

    AuthResponse loginGoogle(GoogleLoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse);

    default AuthResponse loginGoogle(GoogleLoginRequest request) {
        return loginGoogle(request, null, null);
    }

    Page<AuthResponse> handleGetAllUser(Pageable pageable);

    void sendEmailOtp(EmailOtpRequest request);

    void verifyEmailOtp(EmailOtpVerifyRequest request);

    AuthResponse findByEmail(EmailOtpRequest emailOtpRequest);
}
