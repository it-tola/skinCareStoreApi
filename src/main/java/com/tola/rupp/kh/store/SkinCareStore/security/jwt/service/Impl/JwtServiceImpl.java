package com.tola.rupp.kh.store.SkinCareStore.security.jwt.service.Impl;

import com.tola.rupp.kh.store.SkinCareStore.common.entity.User;
import com.tola.rupp.kh.store.SkinCareStore.config.property.JwtProperties;
import com.tola.rupp.kh.store.SkinCareStore.security.jwt.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final JwtProperties jwtProperty;

    @Override
    public String generateAccessToken(User user) {
        return generateToken(
                user,
                jwtProperty.getAccessExpiration()
        );
    }


    @Override
    public String generateRefreshToken(User user) {
        return generateToken(
                user,
                jwtProperty.getRefreshExpiration()
        );
    }

    @Override
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    @Override
    public boolean isValid(String token, UserDetails userDetails) {
        try {
            String username = extractUsername(token);
            return username.equals(userDetails.getUsername())
                    && !isExpired(token);
        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private String generateToken(User user, Long expiration) {

        String username = user.getPhoneNumber() != null
                ? user.getPhoneNumber()
                : user.getEmail();

        return Jwts.builder()
                .subject(username)
                .claim("role", user.getRole().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(signingKey(), Jwts.SIG.HS256)
                .compact();
    }

    private boolean isExpired(String token) {
        return extractAllClaims(token)
                .getExpiration()
                .before(new Date());
    }

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey signingKey() {
        try {
            byte[] digest = MessageDigest
                    .getInstance("SHA-256")
                    .digest(jwtProperty
                                    .getSecret()
                                    .getBytes(StandardCharsets.UTF_8)
                    );
            return Keys.hmacShaKeyFor(digest);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to create JWT signing key",
                    e
            );
        }
    }
}