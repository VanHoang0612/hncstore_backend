package com.hoang.hncstore_backend.auth.controller;

import com.hoang.hncstore_backend.auth.service.AuthService;
import com.hoang.hncstore_backend.core.response.ApiResponse;
import com.hoang.hncstore_backend.core.response.ResponseHelper;
import com.hoang.hncstore_backend.iam.dto.auth.request.AuthSessionResult;
import com.hoang.hncstore_backend.iam.dto.auth.request.LoginRequest;
import com.hoang.hncstore_backend.iam.dto.auth.request.RegisterRequest;
import com.hoang.hncstore_backend.iam.dto.auth.request.SendRegistratorOtpRequest;
import com.hoang.hncstore_backend.iam.dto.auth.response.LoginResponse;
import com.hoang.hncstore_backend.iam.enums.AuthCode;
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
@RequestMapping("/auth")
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
        LoginResponse loginResponse = result.loginResponse();

        ResponseCookie refreshCookie =
                ResponseCookie.from("refreshToken", result.refreshToken())
                        .httpOnly(true)
                        .secure(false)
                        .path("/api/v1/auth")
                        .maxAge(result.refreshTokenExpiresInSeconds())
                        .build();
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
        return responseHelper.buildSuccess(AuthCode.LOGIN_SUCCESS, null, loginResponse);
    }

    @PostMapping("/oauth2/exchange")
    public ResponseEntity<ApiResponse<LoginResponse>> exchange() {
        return null;
    }

}
