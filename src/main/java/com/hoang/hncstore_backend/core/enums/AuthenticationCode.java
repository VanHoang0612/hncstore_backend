package com.hoang.hncstore_backend.core.enums;

import com.hoang.hncstore_backend.core.response.ResponseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum AuthenticationCode implements ResponseCode {
    ACCOUNT_DISABLED("auth.error.account.disabled", "ACCOUNT-DISABLED", HttpStatus.FORBIDDEN),
    ACCOUNT_LOCKED("auth.error.account.locked", "ACCOUNT-LOCKED", HttpStatus.FORBIDDEN),
    UNAUTHORIZED("auth.error.unauthorized", "UNAUTHORIZED", HttpStatus.UNAUTHORIZED),

    INVALID_CREDENTIALS("auth.error.invalid_credentials", "INVALID-CREDENTIALS", HttpStatus.UNAUTHORIZED);

    private final String messageKey;
    private final String code;
    private final HttpStatus httpStatus;
}
