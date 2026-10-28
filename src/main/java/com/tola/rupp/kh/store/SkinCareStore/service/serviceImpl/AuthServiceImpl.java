package com.tola.rupp.kh.store.SkinCareStore.service.serviceImpl;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.audit.annotation.Auditable;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.AuditActions;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.Role;
import com.tola.rupp.kh.store.SkinCareStore.common.enums.UserStatus;
import com.tola.rupp.kh.store.SkinCareStore.config.property.GoogleProperties;
import com.tola.rupp.kh.store.SkinCareStore.dto.auth.*;
import com.tola.rupp.kh.store.SkinCareStore.dto.request.GoogleLoginRequest;
import com.tola.rupp.kh.store.SkinCareStore.exception.DuplicateResourceException;
import com.tola.rupp.kh.store.SkinCareStore.exception.ResourceNotFoundException;
import com.tola.rupp.kh.store.SkinCareStore.exception.TooManyAttemptsException;
import com.tola.rupp.kh.store.SkinCareStore.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ToString
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final TwilioOtpService twilioOtpService;
    private final EmailOtpService emailOtpService;
    private final GoogleProperties googleConfig;
    private final AuditServiceImpl auditService;
    private final LoginAttemptService loginAttemptService;

    @Override
    @Transactional
    @CacheEvict(value = "register", allEntries = true)
    @Auditable(actions = AuditActions.REGISTER, module = "AUTH", description = "Register Account")
    public AuthResponse register(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("Email is already registered.");
        }
        if (userRepository.existsByPhoneNumber(registerRequest.getPhoneNumber())) {
            throw new DuplicateResourceException("Phone number is already registered.");
        }

        // Never trust frontend-supplied roles for public self-registration: enforce ROLE_USER
        User user = User.builder()
                .email(registerRequest.getEmail())
                .phoneNumber(registerRequest.getPhoneNumber())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .gender(registerRequest.getGender())
                .provider("System TKL")
                .status(UserStatus.PENDING)
                .role(Role.ROLE_USER)
                .build();

        User savedUser = userRepository.save(user);
        twilioOtpService.sendOtp(savedUser.getPhoneNumber());
        return toAuthResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    @CacheEvict(value = "login", allEntries = true)
    @Auditable(actions = AuditActions.LOGIN, module = "AUTH", description = "Login Account")
    public AuthResponse login(LoginRequest loginRequest, String ip, HttpServletRequest request, HttpServletResponse response) {

        if (loginAttemptService.isBlocked(ip)) {
            throw new TooManyAttemptsException(loginAttemptService.getBlockMessage(ip));
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    loginRequest.getPhoneNumber(),
                    loginRequest.getPassword()));
        } catch (BadCredentialsException e) {
            loginAttemptService.loginFailed(ip);
            throw e;
        }

        User user = userRepository.findByPhoneNumber(loginRequest.getPhoneNumber())
                .or(() -> userRepository.findByEmail(loginRequest.getPhoneNumber()))
                .orElseThrow(() -> new BadCredentialsException("Invalid phone number or password."));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new DisabledException("Account is not active. Verify OTP before login.");
        }
        loginAttemptService.loginSucceeded(ip);

        // Session creation and fixation protection
        if (request != null) {
            if (request.getSession(false) != null) {
                request.changeSessionId();
            }
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            if (response != null && securityContextRepository != null) {
                securityContextRepository.saveContext(context, request, response);
            }
            HttpSession session = request.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        }

        return toAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BadCredentialsException("Unauthenticated");
        }
        String identifier = authentication.getName();
        User user = userRepository.findByPhoneNumber(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new ResourceNotFoundException("User not found with identifier: " + identifier));
        return toAuthResponse(user);
    }

    @Override
    public String sendOtp(OtpRequest otpRequest) {
        User user = userRepository.findByPhoneNumber(otpRequest.getPhoneNumber())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with phone number: " + otpRequest.getPhoneNumber()));
        return twilioOtpService.sendOtp(user.getPhoneNumber());
    }

    @Override
    @Transactional
    @Auditable(actions = AuditActions.UPDATE, module = "AUTH", description = "Verify OTP Account")
    public void verifyOtp(OtpVerifyRequest otpVerifyRequest) {
        User user = userRepository.findByPhoneNumber(otpVerifyRequest.getPhoneNumber())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with phone number: " + otpVerifyRequest.getPhoneNumber()));

        if (!twilioOtpService.verifyOtp(user.getPhoneNumber(), otpVerifyRequest.getCode())) {
            throw new BadCredentialsException("Invalid OTP code.");
        }

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    @Override
    @Auditable(actions = AuditActions.LOGIN, module = "AUTH", description = "Login Account With Google")
    public AuthResponse loginGoogle(GoogleLoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {

        GoogleIdToken.Payload payload = verifyGoogleToken(request.getToken());
        String firstName = (String) payload.get("given_name");
        String lastName = (String) payload.get("family_name");
        String email = payload.getEmail();
        String avatar = (String) payload.get("picture");
        User user = userRepository
                .findByEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setFirstName(firstName);
                    newUser.setLastName(lastName);
                    newUser.setAvatar(avatar);
                    newUser.setProvider("GOOGLE");
                    newUser.setProviderId(payload.getSubject());
                    newUser.setRole(Role.ROLE_USER);
                    newUser.setStatus(UserStatus.ACTIVE);
                    return userRepository.save(newUser);
                });

        if (httpRequest != null) {
            if (httpRequest.getSession(false) != null) {
                httpRequest.changeSessionId();
            }
            Authentication auth = new UsernamePasswordAuthenticationToken(
                    user.getUsername(), null, user.getAuthorities());
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);
            if (httpResponse != null && securityContextRepository != null) {
                securityContextRepository.saveContext(context, httpRequest, httpResponse);
            }
            HttpSession session = httpRequest.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        }

        return toAuthResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuthResponse> handleGetAllUser(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toAuthResponse);
    }

    private GoogleIdToken.Payload verifyGoogleToken(String token) {
        try {
            GoogleIdTokenVerifier verifier =
                    new GoogleIdTokenVerifier.Builder(
                            new NetHttpTransport(),
                            GsonFactory.getDefaultInstance())
                            .setAudience(googleConfig.getClientIds())
                            .build();
            GoogleIdToken idToken = verifier.verify(token);
            if (idToken == null) {
                throw new RuntimeException("Invalid Google token");
            }
            return idToken.getPayload();
        } catch (Exception e) {
            throw new RuntimeException("Google authentication failed");
        }
    }

    private AuthResponse toAuthResponse(User user) {
        return AuthResponse.builder()
                .id(user.getId())
                .userId(user.getId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .build();
    }

    // ─── Email OTP ────────────────────────────────────────────────────────────

    @Override
    public void sendEmailOtp(EmailOtpRequest request) {
        userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No account found with email: " + request.getEmail()));
        emailOtpService.sendOtp(request.getEmail());
    }

    @Override
    @Transactional
    @Auditable(actions = AuditActions.UPDATE, module = "AUTH", description = "Verify Email OTP")
    public void verifyEmailOtp(EmailOtpVerifyRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No account found with email: " + request.getEmail()));

        if (!emailOtpService.verifyOtp(request.getEmail(), request.getCode())) {
            throw new BadCredentialsException("Invalid or expired OTP code.");
        }

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    @Override
    public AuthResponse findByEmail(EmailOtpRequest email) {
        User user = userRepository
                .findByEmail(email.getEmail().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return toAuthResponse(user);
    }
}
