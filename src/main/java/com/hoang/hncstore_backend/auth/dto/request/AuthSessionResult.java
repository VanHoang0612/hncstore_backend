package com.hoang.hncstore_backend.auth.dto.request;

import com.hoang.hncstore_backend.auth.dto.response.LoginResponse;
import lombok.Builder;

@Builder
public record AuthSessionResult(
        LoginResponse loginResponse,
        String refreshToken,
        long refreshTokenExpiresInSeconds
) {
}
