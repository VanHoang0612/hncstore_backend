package com.hoang.hncstore_backend.auth.oauth2;

import com.hoang.hncstore_backend.auth.enums.AuthProvider;
import com.hoang.hncstore_backend.core.enums.CommonCode;
import com.hoang.hncstore_backend.core.exception.BusinessException;
import com.hoang.hncstore_backend.iam.entity.Role;
import com.hoang.hncstore_backend.iam.entity.User;
import com.hoang.hncstore_backend.iam.entity.UserCredential;
import com.hoang.hncstore_backend.iam.enums.UserStatus;
import com.hoang.hncstore_backend.iam.repository.RoleRepository;
import com.hoang.hncstore_backend.iam.repository.UserCredentialRepository;
import com.hoang.hncstore_backend.iam.repository.UserRepository;
import com.hoang.hncstore_backend.iam.service.UserCredentialService;
import com.hoang.hncstore_backend.iam.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {
    private final UserRepository userRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final RoleRepository roleRepository;
    private final UserCredentialService userCredentialService;
    private final UserService userService;

    @Override
    @Transactional
    public OidcUser loadUser(@NonNull OidcUserRequest userRequest) throws OAuth2AuthenticationException {

        OidcUser oidcUser = super.loadUser(userRequest);

        String providerUserId = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        boolean emailVerified = Boolean.TRUE.equals(oidcUser.getEmailVerified());

        if (!emailVerified || email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("unverified_email"), "Google email is not " +
                    "verified");
        }

        User user = userCredentialRepository.findByProviderAndProviderId(AuthProvider.GOOGLE, providerUserId)
                .map(UserCredential::getUser)
                .or(() -> userRepository.findByEmail(email))
                .orElseGet(() -> createNewUser(email, oidcUser.getFullName()));

        boolean hasGoogleCredential = user.getCredentials().stream()
                .anyMatch(credential ->
                        credential.getProvider().equals(AuthProvider.GOOGLE)
                                && Objects.equals(credential.getProviderId(), providerUserId));

        if (!hasGoogleCredential) {
            UserCredential googleCredential = UserCredential.builder()
                    .email(email)
                    .provider(AuthProvider.GOOGLE)
                    .providerId(providerUserId)
                    .user(user)
                    .build();

            user.addCredential(googleCredential);
        }

        User savedUser = userRepository.save(user);

        Map<String, Object> attributes = new HashMap<>(oidcUser.getAttributes());
        attributes.put("systemUserId", savedUser.getId());

        return new DefaultOidcUser(
                oidcUser.getAuthorities(),
                oidcUser.getIdToken(),
                oidcUser.getUserInfo(),
                "sub") {
            @Override
            public @NonNull Map<String, Object> getAttributes() {
                return attributes;
            }
        };
    }


    private User createNewUser(String email, String fullName) {
        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseThrow(() -> {
                    log.error("Default role CUSTOMER not found");
                    return new BusinessException(CommonCode.INTERNAL_SERVER_ERROR, null);
                });
        String username = userService.generateUniqueUsername();

        User user = User.builder()
                .email(email)
                .username(username)
                .fullName(fullName)
                .status(UserStatus.ACTIVE)
                .build();

        user.addRole(customerRole);
        return user;
    }
}
