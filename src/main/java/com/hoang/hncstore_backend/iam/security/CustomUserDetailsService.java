package com.hoang.hncstore_backend.iam.security;

import com.hoang.hncstore_backend.auth.enums.AuthProvider;
import com.hoang.hncstore_backend.iam.cache.RbacCacheService;
import com.hoang.hncstore_backend.iam.entity.User;
import com.hoang.hncstore_backend.iam.entity.UserCredential;
import com.hoang.hncstore_backend.iam.enums.CredentialStatus;
import com.hoang.hncstore_backend.iam.enums.UserStatus;
import com.hoang.hncstore_backend.iam.repository.UserCredentialRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserCredentialRepository userCredentialRepository;
    private final RbacCacheService rbacCacheService;

    /**
     *
     * @param identifier identification info used to log in (phone number or email or username).
     * @return
     */
    @Override
    @NonNull
    public UserDetails loadUserByUsername(@NonNull String identifier) {
        UserCredential userCredential = userCredentialRepository.findByLoginIdentifier(identifier, AuthProvider.LOCAL)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials for identifier:" + identifier));

        User user = userCredential.getUser();
        Set<String> permissions = rbacCacheService.getUserPermissions(user.getId());
        Set<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());

        boolean isEnabled = user.getStatus() == UserStatus.ACTIVE
                && userCredential.getStatus() == CredentialStatus.ACTIVE;
        boolean isAccountNonLocked = user.getStatus() != UserStatus.LOCKED;

        return CustomUserDetails.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .password(userCredential.getPassword())
                .isEnabled(isEnabled)
                .isAccountNonLocked(isAccountNonLocked)
                .authorities(authorities)
                .build();
    }
}
