package com.hoang.hncstore_backend.iam.dto.auth.request;

import com.hoang.hncstore_backend.iam.dto.auth.response.LoginResponse;
import lombok.Builder;

@Builder
public record AuthSessionResult(
        LoginResponse loginResponse,
        String refreshToken,
        long refreshTokenExpiresInSeconds
) {
}
