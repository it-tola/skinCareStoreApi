package com.tola.rupp.kh.store.SkinCareStore.controllerTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.Role;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.UserStatus;
import com.tola.rupp.kh.store.SkinCareStore.controller.AuthController;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.*;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.GoogleLoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.service.AuthService;
import com.tola.rupp.kh.store.SkinCareStore.service.PayloadDecryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private AuthService authService;

    @Mock
    private PayloadDecryptionService payloadDecryptionService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(authController)
                .build();
    }

    private AuthResponse sampleAuthResponse() {
        UUID id = UUID.randomUUID();
        return AuthResponse.builder()
                .id(id)
                .userId(id)
                .email("jane@example.com")
                .phoneNumber("+85512345678")
                .firstName("Jane")
                .lastName("Doe")
                .role(Role.ROLE_USER)
                .status(UserStatus.ACTIVE)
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
        request.setGender("FEMALE");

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

        verify(authService).register(any(RegisterRequest.class));
    }

    @Test
    @DisplayName("POST /auth/login - success with plain JSON and safe response (no JWT)")
    void login_returnsOk() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setPhoneNumber("+85512345678");
        request.setPassword("Password123!");

        when(authService.login(any(LoginRequest.class), anyString(), any(), any()))
                .thenReturn(sampleAuthResponse());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Login Successfully"))
                .andExpect(jsonPath("$.data.email")
                        .value("jane@example.com"))
                .andExpect(jsonPath("$.data.role")
                        .value("ROLE_USER"))
                .andExpect(jsonPath("$.data.accessToken").doesNotExist())
                .andExpect(jsonPath("$.data.refreshToken").doesNotExist());

        verify(authService).login(any(LoginRequest.class), anyString(), any(), any());
    }

    @Test
    @DisplayName("POST /auth/login - uses X-Forwarded-For")
    void login_usesForwardedForHeader() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setPhoneNumber("+85512345678");
        request.setPassword("Password123!");

        when(authService.login(any(LoginRequest.class), eq("203.0.113.5"), any(), any()))
                .thenReturn(sampleAuthResponse());

        mockMvc.perform(post("/auth/login")
                        .header("X-Forwarded-For", "203.0.113.5, 10.0.0.1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(authService).login(any(LoginRequest.class), eq("203.0.113.5"), any(), any());
    }

    @Test
    @DisplayName("GET /auth/me - returns 200 with user profile when authenticated")
    void getMe_whenAuthenticated_returnsProfile() throws Exception {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "+85512345678", null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        when(authService.getCurrentUser(any(Authentication.class)))
                .thenReturn(sampleAuthResponse());

        mockMvc.perform(get("/auth/me").principal(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Current user profile retrieved successfully"))
                .andExpect(jsonPath("$.data.email").value("jane@example.com"))
                .andExpect(jsonPath("$.data.role").value("ROLE_USER"));

        verify(authService).getCurrentUser(any(Authentication.class));
    }

    @Test
    @DisplayName("GET /auth/me - returns 401 when unauthenticated")
    void getMe_whenUnauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Unauthenticated"));
    }

    @Test
    @DisplayName("POST /auth/logout - returns 200 and success message")
    void logout_returnsOk() throws Exception {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                "+85512345678", null, List.of(new SimpleGrantedAuthority("ROLE_USER")));

        mockMvc.perform(post("/auth/logout").principal(auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out successfully"));
    }

    @Test
    @DisplayName("GET /auth/csrf - returns token when present")
    void getCsrfToken_returnsToken() throws Exception {
        DefaultCsrfToken token = new DefaultCsrfToken("X-XSRF-TOKEN", "_csrf", "test-csrf-token");

        mockMvc.perform(get("/auth/csrf").requestAttr(CsrfToken.class.getName(), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("CSRF token retrieved"))
                .andExpect(jsonPath("$.data.token").value("test-csrf-token"))
                .andExpect(jsonPath("$.data.headerName").value("X-XSRF-TOKEN"));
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

        verify(authService).sendOtp(any(OtpRequest.class));
    }

    @Test
    @DisplayName("POST /auth/otp/verify - success")
    void verifyOtp_returnsOk() throws Exception {
        OtpVerifyRequest request = new OtpVerifyRequest();
        request.setPhoneNumber("+85512345678");
        request.setCode("123456");

        doNothing().when(authService).verifyOtp(any(OtpVerifyRequest.class));

        mockMvc.perform(post("/auth/otp/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("OTP verified successfully."));

        verify(authService).verifyOtp(any(OtpVerifyRequest.class));
    }

    @Test
    @DisplayName("POST /auth/google - success")
    void googleLogin_returnsOk() throws Exception {
        GoogleLoginRequest request = new GoogleLoginRequest();
        request.setToken("google-id-token");

        when(authService.loginGoogle(any(GoogleLoginRequest.class), any(), any()))
                .thenReturn(sampleAuthResponse());

        mockMvc.perform(post("/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("signIn with google successfully"))
                .andExpect(jsonPath("$.data.email")
                        .value("jane@example.com"));

        verify(authService).loginGoogle(any(GoogleLoginRequest.class), any(), any());
    }
}
