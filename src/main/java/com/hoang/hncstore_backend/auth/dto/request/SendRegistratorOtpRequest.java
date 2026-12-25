package com.hoang.hncstore_backend.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendRegistratorOtpRequest(
        @NotBlank(message = "validation.not_blank")
        @Size(min = 10, max = 10, message = "validation.size")
        String phoneNumber
) {
}
