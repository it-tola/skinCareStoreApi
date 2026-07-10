package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.GoogleLoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.RegisterRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.AuthResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.LoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpVerifyRequest;
import com.tola.rupp.kh.store.SkinCareStore.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("register")
    public ResponseEntity<SingleResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.ok(SingleResponse.success("Registered successfully. Verify OTP before login.", authService.register(registerRequest)));
    }

    @PostMapping("login")
    public ResponseEntity<SingleResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(SingleResponse.success("Logged in successfully.", authService.login(loginRequest)));
    }

    @PostMapping("otp/send")
    public ResponseEntity<SingleResponse<String>> sendOtp(@Valid @RequestBody OtpRequest otpRequest) {
        String mockOtp = authService.sendOtp(otpRequest);
        return ResponseEntity.ok(SingleResponse.success("OTP sent successfully.", mockOtp));
    }

    @PostMapping("otp/verify")
    public ResponseEntity<SingleResponse<Void>> verifyOtp(@Valid @RequestBody OtpVerifyRequest otpVerifyRequest) {
        authService.verifyOtp(otpVerifyRequest);
        return ResponseEntity.ok(SingleResponse.success("OTP verified successfully.", null));
    }

    @PostMapping("/google")
    public ResponseEntity<SingleResponse<AuthResponse>> googleLogin(@RequestBody GoogleLoginRequest request){
        return ResponseEntity.ok(SingleResponse.success("signIn with google successfully",authService.loginGoogle(request)));
    }
}
