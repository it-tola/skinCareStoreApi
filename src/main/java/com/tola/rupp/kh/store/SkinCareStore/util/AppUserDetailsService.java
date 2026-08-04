package com.tola.rupp.kh.store.SkinCareStore.util;

import com.tola.rupp.kh.store.SkinCareStore.Repository.UserRepository;
import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    @Override
    @Transactional(readOnly = true)
    @NullMarked
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {

        User user = userRepository.findByPhoneNumber(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new UsernameNotFoundException("User not found with: " + identifier));
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getPhoneNumber() != null ? user.getPhoneNumber() : user.getEmail())
                .password(user.getPassword() != null ? user.getPassword() : "")
                .authorities(user.getAuthorities())
                .build();
    }

//    private String resolveUserIdIfAuthenticated() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//
//        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
//            return null;
//        }
//
//        Object principal = auth.getPrincipal();
//
//        if (principal instanceof UserDetails userDetails) {
//            return userDetails.getUsername(); // this will be phone number or email
//        }
//
//        return auth.getName(); // fallback
//    }
}
