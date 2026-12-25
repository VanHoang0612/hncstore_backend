package com.hoang.hncstore_backend.auth.dto;

import lombok.Builder;

import java.util.UUID;

@Builder
public record OAuth2ExchangePayload(
        UUID userId,
        String accessToken,
        String refreshToken
) {

}
