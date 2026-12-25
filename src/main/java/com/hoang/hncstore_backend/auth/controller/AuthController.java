package com.hoang.hncstore_backend.auth.controller;

import com.hoang.hncstore_backend.auth.dto.request.*;
import com.hoang.hncstore_backend.auth.dto.response.LoginResponse;
import com.hoang.hncstore_backend.auth.enums.AuthCode;
import com.hoang.hncstore_backend.auth.service.AuthService;
import com.hoang.hncstore_backend.core.response.ApiResponse;
import com.hoang.hncstore_backend.core.response.ResponseHelper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("${app.api.prefix}/auth")
public class AuthController {
    private final AuthService authService;
    private final ResponseHelper responseHelper;

    @PostMapping("/send-registration-otp")
    public ResponseEntity<ApiResponse<Void>> sendRegistrationOtp(@Valid @RequestBody SendRegistratorOtpRequest request) {
        authService.sendRegistratorOtp(request);
        return responseHelper.buildSuccess(AuthCode.SEND_OTP_SUCCESS, null, null);
    }


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return responseHelper.buildSuccess(AuthCode.REGISTER_SUCCESS, null, null);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {
        AuthSessionResult result = authService.login(request);

        ResponseCookie refreshCookie =
                ResponseCookie.from("refreshToken", result.refreshToken())
                        .httpOnly(true)
                        .secure(false)
                        .path("/api/v1/auth")
                        .maxAge(result.refreshTokenExpiresInSeconds())
                        .build();
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        return responseHelper.buildSuccess(AuthCode.LOGIN_SUCCESS, null, result.loginResponse());
    }

    @PostMapping("/oauth2/exchange")
    public ResponseEntity<ApiResponse<LoginResponse>> exchange(
            @Valid @RequestBody ExchangeRequest request,
            HttpServletResponse response
    ) {
        AuthSessionResult result = authService.exchange(request);

        ResponseCookie refreshCookie =
                ResponseCookie.from("refreshToken", result.refreshToken())
                        .httpOnly(true)
                        .secure(false)
                        .path("/api/v1/auth")
                        .maxAge(result.refreshTokenExpiresInSeconds())
                        .build();
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        return responseHelper.buildSuccess(AuthCode.LOGIN_SUCCESS, null, result.loginResponse());
    }

}
