package com.hoang.hncstore_backend.iam.security;

import com.hoang.hncstore_backend.iam.entity.User;
import com.hoang.hncstore_backend.iam.entity.UserCredential;
import com.hoang.hncstore_backend.iam.enums.CredentialStatus;
import com.hoang.hncstore_backend.iam.enums.UserStatus;
import lombok.Getter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Getter
public class CustomUserDetails implements UserDetails {

    private final User user;
    private final UserCredential userCredential;

    public CustomUserDetails(UserCredential userCredential) {
        this.userCredential = userCredential;
        this.user = userCredential.getUser();
    }

    @Override
    @NonNull
    public String getUsername() {
        if (StringUtils.hasText(userCredential.getUsername())) {
            return userCredential.getUsername();
        }
        if (StringUtils.hasText(userCredential.getPhoneNumber())) {
            return userCredential.getPhoneNumber();
        }
        if (StringUtils.hasText(userCredential.getEmail())) {
            return userCredential.getEmail();
        }
        throw new IllegalArgumentException("No identifier found");
    }

    @Override
    public @Nullable String getPassword() {
        return userCredential.getPassword();
    }

    @Override
    public boolean isEnabled() {
        boolean userActive = user != null && user.getStatus() == UserStatus.ACTIVE;
        boolean credentialActive = userCredential.getStatus() == CredentialStatus.ACTIVE;
        return userActive && credentialActive;
    }

    @Override
    public boolean isAccountNonLocked() {
        return user != null && user.getStatus() != UserStatus.LOCKED;
    }


    @Override
    @NonNull
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return authorities;
        }
        user.getRoles().forEach(role -> {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
            role.getPermissions().forEach(permission ->
                    authorities.add(new SimpleGrantedAuthority(permission.getName()))
            );
        });
        return authorities;
    }
}
