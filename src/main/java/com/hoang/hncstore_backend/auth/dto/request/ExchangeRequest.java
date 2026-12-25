package com.hoang.hncstore_backend.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ExchangeRequest(
        @NotBlank(message = "validation.not_blank")
        String code
) {
}
