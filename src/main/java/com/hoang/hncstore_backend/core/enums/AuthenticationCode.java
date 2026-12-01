package com.hoang.hncstore_backend.core.enums;

import com.hoang.hncstore_backend.core.response.ResponseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum AuthenticationCode implements ResponseCode {
    ACCOUNT_DISABLED("account.disabled", "ACCOUNT_DISABLED", HttpStatus.FORBIDDEN),
    ACCOUNT_LOCKED("account.locked", "ACCOUNT_LOCKED", HttpStatus.FORBIDDEN),
    UNAUTHORIZED("unauthorized", "UNAUTHORIZED", HttpStatus.UNAUTHORIZED),

    ;

    private final String messageKey;
    private final String code;
    private final HttpStatus httpStatus;
}
