package com.hoang.hncstore_backend.auth.service;

import com.hoang.hncstore_backend.core.enums.CommonCode;
import com.hoang.hncstore_backend.core.exception.BusinessException;
import com.hoang.hncstore_backend.core.security.jwt.JwtService;
import com.hoang.hncstore_backend.iam.dto.auth.OtpSession;
import com.hoang.hncstore_backend.iam.dto.auth.request.AuthSessionResult;
import com.hoang.hncstore_backend.iam.dto.auth.request.LoginRequest;
import com.hoang.hncstore_backend.iam.dto.auth.request.RegisterRequest;
import com.hoang.hncstore_backend.iam.dto.auth.request.SendRegistratorOtpRequest;
import com.hoang.hncstore_backend.iam.dto.auth.response.LoginResponse;
import com.hoang.hncstore_backend.iam.entity.Role;
import com.hoang.hncstore_backend.iam.entity.User;
import com.hoang.hncstore_backend.iam.entity.UserCredential;
import com.hoang.hncstore_backend.iam.enums.*;
import com.hoang.hncstore_backend.iam.mapper.UserMapper;
import com.hoang.hncstore_backend.iam.repository.RoleRepository;
import com.hoang.hncstore_backend.iam.repository.UserCredentialRepository;
import com.hoang.hncstore_backend.iam.repository.UserRepository;
import com.hoang.hncstore_backend.iam.security.CustomUserDetails;
import com.hoang.hncstore_backend.notification.service.SmsService;
import com.hoang.hncstore_backend.notification.utils.DataNormalize;
import com.hoang.hncstore_backend.storage.StorageModuleApi;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthService {

    UserCredentialRepository userCredentialRepository;
    OtpService otpService;
    SmsService smsService;
    UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final StorageModuleApi storageModuleApi;
    private final RoleRepository roleRepository;

    public void sendRegistratorOtp(SendRegistratorOtpRequest request) {
        String normalizedPhoneNumber = DataNormalize.normalizePhoneNumber(request.phoneNumber());
        OtpSession otpSession = otpService.createOtpSession(normalizedPhoneNumber, OtpPurpose.REGISTER);
        String body = "Your OTP is: " + otpSession.otp() + ". Valid for " + OtpService.DEFAULT_TTL_IN_MINUTES +
                " minutes.";
        smsService.sendSms(normalizedPhoneNumber, body);
    }

    @Transactional
    public void register(RegisterRequest request) {
        String phoneNumber = DataNormalize.normalizePhoneNumber(request.phoneNumber());
//        boolean isValidOtp = otpService.verifyOtp(phoneNumber, request.otp());
        if (true) {
            if (userCredentialRepository.existsByPhoneNumber((phoneNumber))) {
                throw new BusinessException(AuthCode.REGISTERED, UserLabel.PHONE_NUMBER);
            }
            User user;
            Optional<User> existingUserOpt = userRepository.findByPhoneNumber(phoneNumber);
            UserCredential userCredential = UserCredential.builder()
                    .phoneNumber(phoneNumber)
                    .password(passwordEncoder.encode(request.password()))
                    .provider(AuthProvider.LOCAL)
                    .status(CredentialStatus.ACTIVE)
                    .build();
            if (existingUserOpt.isPresent()) {
                // tao tai khoan moi
                user = existingUserOpt.get();
                user.setStatus(UserStatus.ACTIVE);
                userCredential.setUser(user);
                userCredentialRepository.save(userCredential);
            } else {
                // tai user va tai khoan moi

                Role customerRole = roleRepository.findByName(RoleEnum.CUSTOMER.name())
                        .orElseThrow(() -> new BusinessException(CommonCode.NOT_FOUND_WITH, "Role", "name",
                                RoleEnum.CUSTOMER.name()));

                user = User.builder()
                        .phoneNumber(phoneNumber)
                        .status(UserStatus.ACTIVE)
                        .build();

                user.addRole(customerRole);

                userCredential.setUser(user);
                user.addCredential(userCredential);
                userRepository.save(user);
            }

        } else {
            throw new BusinessException(AuthCode.OTP_INVALID, null);
        }

    }

    public AuthSessionResult login(@Valid LoginRequest request) {
        String identifier = DataNormalize.normalizeIdentifier(request.loginId());
        log.info("identifier: {}", identifier);
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(identifier, request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        User user = userDetails.getUser();
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        String avatarUrl = storageModuleApi.getImageUrl(user.getAvatarPath(),
                user.getAvatarVersion());

        LoginResponse response = LoginResponse.builder()
                .accessToken(accessToken)
                .accessTokenExpiresInSeconds(jwtService.getAccessTokenExpiryMs() / 1000)
                .user(userMapper.toPublicResponse(user, avatarUrl))
                .build();
        return AuthSessionResult.builder()
                .loginResponse(response)
                .refreshToken(refreshToken)
                .refreshTokenExpiresInSeconds(jwtService.getRefreshTokenExpiryMs() / 1000)
                .build();
    }
}
