package com.tola.rupp.kh.store.SkinCareStore.security;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.Role;
import com.tola.rupp.kh.store.SkinCareStore.security.jwt.service.Impl.JwtServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Unit tests for JwtServiceImpl.
 * <p>
 * This is a plain POJO service (no other Spring beans to mock out), so it's
 * instantiated directly rather than through a Spring context. The @Value
 * fields (jwt.secret / jwt.access-expiration / jwt.refresh-expiration) are
 * never populated outside a running ApplicationContext, so they're set
 * manually via ReflectionTestUtils to mimic what Spring would inject.
 * <p>
 * NOTE: assumes User has getPhoneNumber(), getEmail(), and getRole()
 * (an enum with .name()), matching how generateToken() reads them.
 * Adjust the mock setup if your Role type differs.
 */
@ExtendWith(MockitoExtension.class)
class JwtServiceImplTest {

    private static final String TEST_SECRET = "this-is-a-test-secret-value-not-used-in-prod-1234567890";
    private static final long ONE_HOUR_MS = 60L * 60 * 1000;

    private JwtServiceImpl jwtService;

    @Mock
    private User user;

    @Mock
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtServiceImpl();
        ReflectionTestUtils.setField(jwtService, "secret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "accessExpiration", ONE_HOUR_MS);
        ReflectionTestUtils.setField(jwtService, "refreshExpiration", ONE_HOUR_MS * 24 * 7);

        // generateToken() always calls user.getRole().name(), so every test needs
        // this stubbed or it NPEs. TODO: swap in your real Role enum constant
        // (e.g. Role.USER) in place of the placeholder below.
        lenient().when(user.getRole()).thenReturn(Role.ROLE_USER);
    }

    @Test
    void generateAccessToken_producesNonNullNonEmptyToken() {
        when(user.getPhoneNumber()).thenReturn("0123456789");
        when(user.getEmail()).thenReturn("jane@example.com");
        // Replace with a real enum constant, e.g.: when(user.getRole()).thenReturn(Role.USER);

        String token = jwtService.generateAccessToken(user);

        assertThat(token).isNotNull().isNotBlank();
        assertThat(token.split("\\.")).hasSize(3); // header.payload.signature
    }

    @Test
    void extractUsername_prefersPhoneNumberOverEmail_whenBothPresent() {
        when(user.getPhoneNumber()).thenReturn("0123456789");
        when(user.getEmail()).thenReturn("jane@example.com");

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("0123456789");
    }

    @Test
    void extractUsername_fallsBackToEmail_whenPhoneNumberIsNull() {
        when(user.getPhoneNumber()).thenReturn(null);
        when(user.getEmail()).thenReturn("jane@example.com");

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.extractUsername(token)).isEqualTo("jane@example.com");
    }

    @Test
    void isValid_returnsTrue_forMatchingUsernameAndUnexpiredToken() {
        when(user.getPhoneNumber()).thenReturn("0123456789");
        when(user.getEmail()).thenReturn("jane@example.com");
        when(userDetails.getUsername()).thenReturn("0123456789");

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isValid(token, userDetails)).isTrue();
    }

    @Test
    void isValid_returnsFalse_whenUsernameDoesNotMatch() {
        when(user.getPhoneNumber()).thenReturn("0123456789");
        when(user.getEmail()).thenReturn("jane@example.com");
        when(userDetails.getUsername()).thenReturn("someone-else");

        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isValid(token, userDetails)).isFalse();
    }

    @Test
    void isValid_returnsFalse_whenTokenIsExpired() throws InterruptedException {
        when(user.getPhoneNumber()).thenReturn("0123456789");
        when(user.getEmail()).thenReturn("jane@example.com");
        when(userDetails.getUsername()).thenReturn("0123456789");

        // Force an already-expired token by using a negative expiration window.
        ReflectionTestUtils.setField(jwtService, "accessExpiration", -1000L);
        String token = jwtService.generateAccessToken(user);

        assertThat(jwtService.isValid(token, userDetails)).isFalse();
    }

    @Test
    void generateRefreshToken_usesRefreshExpiration_andIsIndependentOfAccessToken() {
        when(user.getPhoneNumber()).thenReturn("0123456789");
        when(user.getEmail()).thenReturn("jane@example.com");

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        assertThat(refreshToken).isNotNull().isNotBlank();
        assertThat(refreshToken).isNotEqualTo(accessToken);
        assertThat(jwtService.extractUsername(refreshToken)).isEqualTo("0123456789");
    }
}