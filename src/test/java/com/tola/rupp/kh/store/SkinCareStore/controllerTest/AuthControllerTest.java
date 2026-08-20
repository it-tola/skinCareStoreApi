package com.tola.rupp.kh.store.SkinCareStore.controllerTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.Role;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.UserStatus;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.AuthResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.LoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpVerifyRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.RegisterRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.GoogleLoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.service.AuthService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    private AuthResponse sampleAuthResponse() {

        return AuthResponse.builder()
                .userId(UUID.randomUUID())
                .email("jane@example.com")
                .phoneNumber("+85512345678")
                .firstName("Jane")
                .lastName("Doe")
                .role(Role.ROLE_USER)
                .status(UserStatus.ACTIVE)
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .build();
    }

    @Test
    @DisplayName("POST /auth/register - success")
    void register_returnsOk() throws Exception {

        RegisterRequest request = new RegisterRequest();

        request.setEmail("jane@example.com");
        request.setPhoneNumber("+85512345678");
        request.setPassword("Password123!");
        request.setFirstName("Jane");
        request.setLastName("Doe");

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(sampleAuthResponse());
        mockMvc.perform(post("/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                                .value("Registered successfully. Verify OTP before login."))
                .andExpect(jsonPath("$.data.email")
                                .value("jane@example.com"));
        verify(authService)
                .register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("POST /auth/login - success")
    void login_returnsOk() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setPhoneNumber("+85512345678");
        request.setPassword("Password123!");
        when(authService.login(any(LoginRequest.class), anyString()))
                .thenReturn(sampleAuthResponse());

        mockMvc.perform(post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                                .value("Login Successfully"))
                .andExpect(jsonPath("$.data.accessToken")
                                .value("access-token"));
        verify(authService)
                .login(any(LoginRequest.class), anyString());
    }

    @Test
    @DisplayName("POST /auth/login - uses X-Forwarded-For")
    void login_usesForwardedForHeader() throws Exception {

        LoginRequest request = new LoginRequest();

        request.setPhoneNumber("+85512345678");
        request.setPassword("Password123!");
        when(authService.login(any(LoginRequest.class), eq("203.0.113.5")))
                .thenReturn(sampleAuthResponse());
        mockMvc.perform(post("/auth/login")
                                .header(
                                        "X-Forwarded-For",
                                        "203.0.113.5, 10.0.0.1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
        verify(authService).login(any(LoginRequest.class), eq("203.0.113.5"));
    }

    @Test
    @DisplayName("POST /auth/otp/send - success")
    void sendOtp_returnsOk() throws Exception {

        OtpRequest request = new OtpRequest();
        request.setPhoneNumber("+85512345678");
        when(authService.sendOtp(any(OtpRequest.class)))
                .thenReturn("123456");
        mockMvc.perform(post("/auth/otp/send")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                                .value("OTP sent successfully."))
                .andExpect(jsonPath("$.data")
                                .value("123456"));
        verify(authService)
                .sendOtp(any(OtpRequest.class));
    }

    @Test
    @DisplayName("POST /auth/otp/verify - success")
    void verifyOtp_returnsOk() throws Exception {

        OtpVerifyRequest request = new OtpVerifyRequest();
        request.setPhoneNumber("+85512345678");
        request.setCode("123456");
        doNothing()
                .when(authService)
                .verifyOtp(any(OtpVerifyRequest.class));
        mockMvc.perform(post("/auth/otp/verify")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                                .value("OTP verified successfully."));
        verify(authService)
                .verifyOtp(any(OtpVerifyRequest.class));
    }

    @Test
    @DisplayName("POST /auth/google - success")
    void googleLogin_returnsOk() throws Exception {

        GoogleLoginRequest request = new GoogleLoginRequest();
        request.setToken("google-id-token");
        when(authService.loginGoogle(
                        any(GoogleLoginRequest.class)))
                .thenReturn(sampleAuthResponse());
        mockMvc.perform(post("/auth/google")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                                .value("signIn with google successfully"))
                .andExpect(jsonPath("$.data.email")
                                .value("jane@example.com"));
        verify(authService).loginGoogle(any(GoogleLoginRequest.class));
    }
}