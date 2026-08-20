package com.tola.rupp.kh.store.SkinCareStore.util;

import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@ToString
@Slf4j
@RequiredArgsConstructor
public class SecurityUtil {
    private final UserRepository userRepository;

    public String getUsername(){
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "SYSTEM";
        }
        if ("anonymousUser".equals(authentication.getPrincipal())) {
            return "SYSTEM";
        }
        return authentication.getName();
    }


    public UUID getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if ("anonymousUser".equals(principal)) {
            return null;
        }
        if (principal instanceof User user) {
            return user.getId();
        }
        if (principal instanceof UserDetails userDetails) {
            String username = userDetails.getUsername();
            Optional<User> userOpt = userRepository.findByPhoneNumber(username)
                    .or(() -> userRepository.findByEmail(username))
                    .or(() -> userRepository.findByUsername(username));
            if (userOpt.isPresent()) {
                return userOpt.get().getId();
            }
        }
        if (principal != null) {
            log.warn("Unexpected principal type for authenticated user: {}",
                    principal.getClass().getName());
        }
        return null;
    }
}
