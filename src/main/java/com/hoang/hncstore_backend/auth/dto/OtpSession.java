package com.hoang.hncstore_backend.auth.dto;

import lombok.Builder;

@Builder
public record OtpSession(
        String sessionId,
        String otp
) {

}
