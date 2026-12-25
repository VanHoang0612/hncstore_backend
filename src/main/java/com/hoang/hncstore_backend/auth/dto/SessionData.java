package com.hoang.hncstore_backend.auth.dto;

import lombok.Builder;
import lombok.With;


@Builder
@With
public record SessionData(
        String contact,
        String otp,
        String purpose,
        boolean verified
) {

}
