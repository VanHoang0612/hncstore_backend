package com.hoang.hncstore_backend.iam.security;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Set;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Builder
public class CustomUserDetails implements UserDetails {

    UUID userId;
    String username;
    String password;
    boolean isEnabled;
    boolean isAccountNonLocked;
    Set<GrantedAuthority> authorities;

    @Override
    @NonNull
    public String getUsername() {
        return username;
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public boolean isEnabled() {
        return isEnabled;
    }

    @Override
    public boolean isAccountNonLocked() {
        return isAccountNonLocked;
    }


    @Override
    @NonNull
    public Set<GrantedAuthority> getAuthorities() {
        return authorities;
    }
}
