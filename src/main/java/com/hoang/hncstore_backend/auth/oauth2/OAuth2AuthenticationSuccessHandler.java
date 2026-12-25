package com.hoang.hncstore_backend.auth.oauth2;

import com.hoang.hncstore_backend.auth.dto.OAuth2ExchangePayload;
import com.hoang.hncstore_backend.auth.enums.AuthProvider;
import com.hoang.hncstore_backend.core.cache.redis.RedisConstants;
import com.hoang.hncstore_backend.core.cache.redis.RedisService;
import com.hoang.hncstore_backend.core.security.jwt.JwtService;
import com.hoang.hncstore_backend.iam.cache.RbacCacheService;
import com.hoang.hncstore_backend.iam.entity.User;
import com.hoang.hncstore_backend.iam.entity.UserCredential;
import com.hoang.hncstore_backend.iam.enums.CredentialStatus;
import com.hoang.hncstore_backend.iam.enums.UserStatus;
import com.hoang.hncstore_backend.iam.mapper.UserMapper;
import com.hoang.hncstore_backend.iam.repository.UserCredentialRepository;
import com.hoang.hncstore_backend.iam.repository.UserRepository;
import com.hoang.hncstore_backend.iam.security.CustomUserDetails;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final UserCredentialRepository userCredentialRepository;
    private final RedisService redisService;
    private final RbacCacheService rbacCacheService;
    private final ObjectMapper objectMapper;
    @Value("${app.oauth2.frontend-redirect-uri}")
    private String frontendRedirectUri;

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public void onAuthenticationSuccess(
            @NonNull HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        OidcUser odicUser = (OidcUser) authentication.getPrincipal();

        UUID userId = odicUser.getAttribute("systemUserId");
        String code = UUID.randomUUID().toString();
        String redisKey = RedisConstants.OAUTH2_PREFIX + RedisConstants.EXCHANGE_PREFIX + code;

        String providerId = odicUser.getSubject();
        UserCredential userCredential =
                userCredentialRepository.findByProviderAndProviderIdWithUser(AuthProvider.GOOGLE,
                                providerId)
                        .orElseThrow(() -> new RuntimeException("User credential not found"));
        User user = userCredential.getUser();

        boolean isEnabled = user.getStatus() == UserStatus.ACTIVE
                && userCredential.getStatus() == CredentialStatus.ACTIVE;
        boolean isAccountNonLocked = user.getStatus() != UserStatus.LOCKED;
        Set<String> permissions = rbacCacheService.getUserPermissions(userId);
        Set<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());

        UserDetails userDetails = CustomUserDetails.builder()
                .username(user.getUsername())
                .isEnabled(isEnabled)
                .isAccountNonLocked(isAccountNonLocked)
                .authorities(authorities)
                .build();

        OAuth2ExchangePayload payload = OAuth2ExchangePayload.builder()
                .userId(userId)
                .accessToken(jwtService.generateAccessToken(userDetails))
                .refreshToken(jwtService.generateRefreshToken(userDetails))
                .build();

        redisService.set(redisKey, objectMapper.writeValueAsString(payload), Duration.ofSeconds(30));

        String targetUrl = UriComponentsBuilder.fromUriString(frontendRedirectUri)
                .queryParam("code", code)
                .build(true)
                .toUriString();
        log.info("Redirecting to {}", targetUrl);
        response.sendRedirect(targetUrl);
    }

}
