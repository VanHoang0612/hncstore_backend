package com.hoang.hncstore_backend.iam.dto.auth.request;

import com.hoang.hncstore_backend.core.annotation.LoginId;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "validation.not_blank")
        @LoginId
        String loginId,

        String password
) {
}
