package com.hoang.hncstore_backend.iam.controller;

import com.hoang.hncstore_backend.core.response.ApiResponse;
import com.hoang.hncstore_backend.core.response.ResponseHelper;
import com.hoang.hncstore_backend.iam.dto.auth.request.RegisterRequest;
import com.hoang.hncstore_backend.iam.dto.auth.request.sendRegistratorOtpRequest;
import com.hoang.hncstore_backend.iam.enums.AuthCode;
import com.hoang.hncstore_backend.iam.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
    public ResponseEntity<ApiResponse<Void>> sendRegistrationOtp(@Valid @RequestBody sendRegistratorOtpRequest request) {
        authService.sendRegistratorOtp(request);
        return responseHelper.buildSuccess(AuthCode.SEND_OTP_SUCCESS, null, null);
    }


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return responseHelper.buildSuccess(AuthCode.REGISTER_SUCCESS, null, null);
    }


}
