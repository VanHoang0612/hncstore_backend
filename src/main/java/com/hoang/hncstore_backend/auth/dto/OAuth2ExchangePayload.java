package com.hoang.hncstore_backend.auth.dto;

import lombok.Builder;

@Builder
public class OAuth2ExchangePayload {
    private String userId;
    private String accessToken;
    private String refreshToken;
}
