package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.Role;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.UserStatus;
import com.tola.rupp.kh.store.SkinCareStore.config.jwt.service.JwtService;
import com.tola.rupp.kh.store.SkinCareStore.dto.RegisterRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.AuthResponse;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.LoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpRequest;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.OtpVerifyRequest;
import com.tola.rupp.kh.store.SkinCareStore.exception.DuplicateResourceException;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.service.AuthService;
import com.tola.rupp.kh.store.SkinCareStore.service.TwilioOtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TwilioOtpService twilioOtpService;
    private final AuditService auditService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("Email is already registered.");
        }
        if (userRepository.existsByPhoneNumber(registerRequest.getPhoneNumber())) {
            throw new DuplicateResourceException("Phone number is already registered.");
        }

        User user = User.builder()
                .email(registerRequest.getEmail())
                .phoneNumber(registerRequest.getPhoneNumber())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .gender(registerRequest.getGender())
                .status(UserStatus.PENDING)
                .role(Role.ROLE_USER)
                .build();

        User savedUser = userRepository.save(user);
        twilioOtpService.sendOtp(savedUser.getPhoneNumber());
        auditService.save(AuditActions.CREATE, "AUTH", "Registered user",
                null,
                Map.of("email", savedUser.getEmail(), "phoneNumber", savedUser.getPhoneNumber(), "status", savedUser.getStatus()),
                savedUser);
        return toAuthResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginRequest.getEmail(),
                loginRequest.getPassword()
        ));

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password."));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new DisabledException("Account is not active. Verify OTP before login.");
        }

        auditService.save(AuditActions.LOGIN, "AUTH", "User logged in",
                null,
                Map.of("email", user.getEmail(), "status", user.getStatus()),
                user);
        return toAuthResponse(user);
    }

    @Override
    public void sendOtp(OtpRequest otpRequest) {
        User user = userRepository.findByPhoneNumber(otpRequest.getPhoneNumber())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with phone number: " + otpRequest.getPhoneNumber()));
        twilioOtpService.sendOtp(user.getPhoneNumber());
    }

    @Override
    @Transactional
    public void verifyOtp(OtpVerifyRequest otpVerifyRequest) {
        User user = userRepository.findByPhoneNumber(otpVerifyRequest.getPhoneNumber())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with phone number: " + otpVerifyRequest.getPhoneNumber()));

        if (!twilioOtpService.verifyOtp(user.getPhoneNumber(), otpVerifyRequest.getCode())) {
            throw new BadCredentialsException("Invalid OTP code.");
        }

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        auditService.save(AuditActions.UPDATE, "AUTH", "Verified OTP",
                null,
                Map.of("email", user.getEmail(), "phoneNumber", user.getPhoneNumber(), "status", user.getStatus()),
                user);
    }

    private AuthResponse toAuthResponse(User user) {
        return AuthResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .accessToken(jwtService.generateAccessToken(user))
                .refreshToken(jwtService.generateRefreshToken(user))
                .build();
    }
}
