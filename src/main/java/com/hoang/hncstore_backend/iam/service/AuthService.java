package com.hoang.hncstore_backend.iam.service;

import com.hoang.hncstore_backend.core.exception.BusinessException;
import com.hoang.hncstore_backend.iam.dto.auth.OtpSession;
import com.hoang.hncstore_backend.iam.dto.auth.request.RegisterRequest;
import com.hoang.hncstore_backend.iam.dto.auth.request.sendRegistratorOtpRequest;
import com.hoang.hncstore_backend.iam.entity.User;
import com.hoang.hncstore_backend.iam.entity.UserCredential;
import com.hoang.hncstore_backend.iam.enums.*;
import com.hoang.hncstore_backend.iam.repository.UserCredentialRepository;
import com.hoang.hncstore_backend.iam.repository.UserRepository;
import com.hoang.hncstore_backend.notification.service.SmsService;
import com.hoang.hncstore_backend.notification.utils.DataNormalize;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthService {

    UserCredentialRepository userCredentialRepository;
    OtpService otpService;
    SmsService smsService;
    UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void sendRegistratorOtp(sendRegistratorOtpRequest request) {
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
                user = User.builder()
                        .phoneNumber(phoneNumber)
                        .status(UserStatus.ACTIVE)
                        .build();

                userCredential.setUser(user);

                Set<UserCredential> credentials = new HashSet<>();
                credentials.add(userCredential);
                user.setCredentials(credentials);

                userRepository.save(user);
            }

        } else {
            throw new BusinessException(AuthCode.OTP_INVALID, null);
        }

    }


}
