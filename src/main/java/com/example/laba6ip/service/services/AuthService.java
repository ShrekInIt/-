package com.example.laba6ip.service.services;

import com.example.laba6ip.api.dto.request.LoginRequest;
import com.example.laba6ip.security.JwtProperties;
import com.example.laba6ip.security.UserPrincipal;
import com.example.laba6ip.security.model.StoredToken;
import com.example.laba6ip.security.model.Tokens;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtEncoder encoder;
    private final JwtProperties properties;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, StoredToken> tokenStorage = new HashMap<>();

    public synchronized Tokens login(LoginRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException("Неверный логин или пароль.");
        }

        var authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.login(), request.password()));

        var user = (UserPrincipal) authentication.getPrincipal();

        tokenStorage.values().removeIf(token -> !token.expiresAt().isAfter(clock.instant()));

        return createTokens(user, UUID.randomUUID().toString());
    }

    public synchronized Tokens refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw invalidRefreshToken();
        }

        var hash = hashToken(refreshToken);
        var stored = tokenStorage.get(hash);

        if (stored == null) {
            throw invalidRefreshToken();
        }

        var now = clock.instant();

        if (!stored.expiresAt().isAfter(now)) {
            revokeFamily(stored.familyId());
            throw invalidRefreshToken();
        }

        if (stored.usedAt() != null && !stored.usedAt().plus(properties.getRefreshGracePeriod()).isAfter(now)) {
            revokeFamily(stored.familyId());
            throw invalidRefreshToken();
        }

        var user = currentUser(stored);

        if (stored.usedAt() != null) {
            return new Tokens(createAccessToken(user), refreshToken, properties.getAccessTtl().toSeconds());
        }

        var tokens = createTokens(user, stored.familyId());

        tokenStorage.put(hash, new StoredToken(
                stored.userId(), stored.username(), stored.familyId(), stored.expiresAt(), now));
        return tokens;
    }

    public synchronized void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }

        var stored = tokenStorage.get(hashToken(refreshToken));

        if (stored != null) {
            revokeFamily(stored.familyId());
        }
    }

    public synchronized void revokeUserTokens(String username) {
        tokenStorage.values().removeIf(token -> token.username().equalsIgnoreCase(username));
    }

    private UserPrincipal currentUser(StoredToken stored) {
        try {
            var user = (UserPrincipal) userService.loadUserByUsername(stored.username());

            if (user.getId().equals(stored.userId()) && user.isAccountNonLocked()) {
                return user;
            }
        } catch (AuthenticationException ignored) {
        }

        revokeFamily(stored.familyId());

        throw invalidRefreshToken();
    }

    private Tokens createTokens(UserPrincipal user, String familyId) {
        var access = createAccessToken(user);
        var bytes = new byte[32];

        random.nextBytes(bytes);

        var refresh = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        tokenStorage.put(hashToken(refresh), new StoredToken(
                user.getId(), user.getUsername(), familyId,
                clock.instant().plus(properties.getRefreshTtl()), null));

        return new Tokens(access, refresh, properties.getAccessTtl().toSeconds());
    }

    private String createAccessToken(UserPrincipal user) {
        var now = clock.instant();

        var roles = user.getAuthorities().stream()
                .map(authority -> Objects.requireNonNull(authority.getAuthority()).substring("ROLE_".length()))
                .toList();

        var claims = JwtClaimsSet.builder()
                .issuer(properties.getIssuer())
                .subject(user.getUsername())
                .issuedAt(now)
                .expiresAt(now.plus(properties.getAccessTtl()))
                .claim("userId", user.getId().toString())
                .claim("roles", roles)
                .build();

        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private String hashToken(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private void revokeFamily(String familyId) {
        tokenStorage.values().removeIf(token -> token.familyId().equals(familyId));
    }

    private BadCredentialsException invalidRefreshToken() {
        return new BadCredentialsException("Недействительный refresh-токен.");
    }
}
