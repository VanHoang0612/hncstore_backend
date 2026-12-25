package com.hoang.hncstore_backend.auth.dto.response;

import com.hoang.hncstore_backend.iam.dto.response.UserResponse;
import lombok.Builder;

@Builder
public record LoginResponse(
        String accessToken,
        String tokenType,
        long accessTokenExpiresInSeconds,
        UserResponse user
) {
    public LoginResponse {
        if (tokenType == null || tokenType.isBlank()) {
            tokenType = "Bearer";
        }
    }


}
