package com.tola.rupp.kh.store.SkinCareStore.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.data.MultipleResponse;
import com.tola.rupp.kh.store.SkinCareStore.data.SingleResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.EncryptedPayloadDto;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.*;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.GoogleLoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.security.ratelimit.RateLimit;
import com.tola.rupp.kh.store.SkinCareStore.service.AuthService;
import com.tola.rupp.kh.store.SkinCareStore.service.PayloadDecryptionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final PayloadDecryptionService payloadDecryptionService;
    private final ObjectMapper objectMapper;

    @PostMapping("register")
    @RateLimit(capacity = 5, refillTokens = 5, refillSeconds = 60, keyType = RateLimit.KeyType.IP)
    public ResponseEntity<SingleResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.ok(SingleResponse.success("Registered successfully. Verify OTP before login.", authService.register(registerRequest)));
    }

    /**
     * Authenticates a user using either an encrypted login payload or plain JSON LoginRequest.
     * Establishes an authenticated HTTP session and returns safe user profile info.
     */
    @PostMapping("/login")
    public ResponseEntity<SingleResponse<AuthResponse>> login(
            @RequestBody String rawBody,
            HttpServletRequest request,
            HttpServletResponse response) throws Exception {

        if (rawBody == null || rawBody.isBlank()) {
            throw new BadCredentialsException("Phone number and password are required.");
        }

        JsonNode body = objectMapper.readTree(rawBody);
        LoginRequest loginRequest;
        if (body.has("payload") && body.get("payload").isObject() && body.get("payload").has("data")) {
            EncryptedPayloadDto payload = objectMapper.treeToValue(body.get("payload"), EncryptedPayloadDto.class);
            String plaintextJson = payloadDecryptionService.decrypt(payload);
            loginRequest = objectMapper.readValue(plaintextJson, LoginRequest.class);
        } else {
            loginRequest = objectMapper.treeToValue(body, LoginRequest.class);
        }

        if (loginRequest == null || loginRequest.getPhoneNumber() == null || loginRequest.getPassword() == null) {
            throw new BadCredentialsException("Phone number and password are required.");
        }

        String ip = extractClientIp(request);
        AuthResponse authResponse = authService.login(loginRequest, ip, request, response);
        return ResponseEntity.ok(SingleResponse.success("Login Successfully", authResponse));
    }

    /**
     * Returns the safe profile and role of the currently authenticated user.
     * Returns 401 if unauthenticated.
     */
    @GetMapping("/me")
    public ResponseEntity<SingleResponse<AuthResponse>> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(SingleResponse.error("Unauthenticated", HttpStatus.UNAUTHORIZED.value()));
        }
        AuthResponse userResponse = authService.getCurrentUser(authentication);
        return ResponseEntity.ok(SingleResponse.success("Current user profile retrieved successfully", userResponse));
    }

    /**
     * Invalidates the HTTP session and clears the security context.
     * CSRF token is required and validated by Spring Security.
     */
    @PostMapping("/logout")
    public ResponseEntity<SingleResponse<Void>> logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        if (authentication != null) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok(SingleResponse.success("Logged out successfully", null));
    }

    /**
     * Provides the CSRF token and header name for Vue / SPA clients.
     */
    @GetMapping("/csrf")
    public ResponseEntity<SingleResponse<Map<String, String>>> getCsrfToken(HttpServletRequest request) {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken == null) {
            csrfToken = (CsrfToken) request.getAttribute("_csrf");
        }
        if (csrfToken == null) {
            return ResponseEntity.ok(SingleResponse.success("CSRF token not available", Map.of()));
        }
        return ResponseEntity.ok(SingleResponse.success("CSRF token retrieved", Map.of(
                "token", csrfToken.getToken(),
                "headerName", csrfToken.getHeaderName(),
                "parameterName", csrfToken.getParameterName()
        )));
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

    // ─── Email OTP ────────────────────────────────────────────────────────────

    @PostMapping("otp/email/send")
    @RateLimit(capacity = 3, refillTokens = 3, refillSeconds = 300)
    public ResponseEntity<SingleResponse<Void>> sendEmailOtp(@Valid @RequestBody EmailOtpRequest request) {
        authService.sendEmailOtp(request);
        return ResponseEntity.ok(SingleResponse.success("OTP sent to " + request.getEmail() + ". Valid for 5 minutes.", null));
    }

    @PostMapping("otp/email/verify")
    @RateLimit(capacity = 5, refillTokens = 5, refillSeconds = 60, keyType = RateLimit.KeyType.IP)
    public ResponseEntity<SingleResponse<Void>> verifyEmailOtp(@Valid @RequestBody EmailOtpVerifyRequest request) {
        authService.verifyEmailOtp(request);
        return ResponseEntity.ok(SingleResponse.success("Email OTP verified. Account is now active.", null));
    }

    @PostMapping("/google")
    @RateLimit(capacity = 5, refillTokens = 5, refillSeconds = 60, keyType = RateLimit.KeyType.IP)
    public ResponseEntity<SingleResponse<AuthResponse>> googleLogin(@RequestBody GoogleLoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        return ResponseEntity.ok(SingleResponse.success("signIn with google successfully", authService.loginGoogle(request, httpRequest, httpResponse)));
    }

    @GetMapping("/viewAll")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MultipleResponse<AuthResponse>> getAllUser(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<AuthResponse> allUser = authService.handleGetAllUser(pageRequest);
        return ResponseEntity.ok(MultipleResponse.success("Get User Successfully", allUser));
    }

    @PostMapping("/find-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SingleResponse<AuthResponse>> getUserByemail(@RequestBody @Validated EmailOtpRequest email) {
        return ResponseEntity.ok(SingleResponse.success("Find User successfully", authService.findByEmail(email)));
    }
}
