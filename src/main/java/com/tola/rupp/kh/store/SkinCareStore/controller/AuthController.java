package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.tola.rupp.kh.store.SkinCareStore.security.ratelimit.RateLimit;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.GoogleLoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.RegisterRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.AuthResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.LoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpVerifyRequest;
import com.tola.rupp.kh.store.SkinCareStore.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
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
    @RateLimit(capacity = 5, refillTokens = 5, refillSeconds = 60, keyType = RateLimit.KeyType.IP)
    public ResponseEntity<SingleResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.ok(SingleResponse.success("Registered successfully. Verify OTP before login.", authService.register(registerRequest)));
    }

    @PostMapping("/login")
    public ResponseEntity<SingleResponse<AuthResponse>> login(@RequestBody @Valid LoginRequest loginRequest, HttpServletRequest request) {

        String ip = extractClientIp(request);
        return ResponseEntity.ok(SingleResponse.success("Login Successfully",authService.login(loginRequest, ip)));
    }

    private String extractClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }

    @PostMapping("otp/send")
    @RateLimit(capacity = 3, refillTokens = 3, refillSeconds = 300)
    public ResponseEntity<SingleResponse<String>> sendOtp(@Valid @RequestBody OtpRequest otpRequest) {
        String mockOtp = authService.sendOtp(otpRequest);
        return ResponseEntity.ok(SingleResponse.success("OTP sent successfully.", mockOtp));
    }

    @PostMapping("otp/verify")
    @RateLimit(capacity = 5, refillTokens = 5, refillSeconds = 60, keyType = RateLimit.KeyType.IP)
    public ResponseEntity<SingleResponse<Void>> verifyOtp(@Valid @RequestBody OtpVerifyRequest otpVerifyRequest) {
        authService.verifyOtp(otpVerifyRequest);
        return ResponseEntity.ok(SingleResponse.success("OTP verified successfully.", null));
    }

    @PostMapping("/google")
    @RateLimit(capacity = 5, refillTokens = 5, refillSeconds = 60, keyType = RateLimit.KeyType.IP)
    public ResponseEntity<SingleResponse<AuthResponse>> googleLogin(@RequestBody GoogleLoginRequest request){
        return ResponseEntity.ok(SingleResponse.success("signIn with google successfully",authService.loginGoogle(request)));
    }
}
