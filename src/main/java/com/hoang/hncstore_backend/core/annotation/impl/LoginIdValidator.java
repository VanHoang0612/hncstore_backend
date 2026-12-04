package com.hoang.hncstore_backend.core.annotation.impl;

import com.hoang.hncstore_backend.core.annotation.LoginId;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LoginIdValidator implements ConstraintValidator<LoginId, String> {

    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
    private static final String USERNAME_REGEX = "^(?=[a-zA-Z0-9])(?!.*[._-]{2})[a-zA-Z0-9._-]*[a-zA-Z][a-zA-Z0-9" +
            "._-]*$(?<![._-])";
    private static final String PHONE_NUMBER_REGEX = "^\\d+$";

    private int usernameMin;
    private int usernameMax;
    private int phoneNumberSize;
    private int emailMax;

    @Override
    public void initialize(LoginId constraintAnnotation) {
        this.usernameMin = constraintAnnotation.usernameMin();
        this.usernameMax = constraintAnnotation.usernameMax();
        this.phoneNumberSize = constraintAnnotation.phoneNumberSize();
        this.emailMax = constraintAnnotation.emailMax();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // Để @NotBlank xử lý trường hợp rỗng/null
        }

        String trimmedValue = value.trim();

        if (trimmedValue.contains("@")) {
            if (trimmedValue.length() > emailMax) {
                return addViolation(context, "{validation.login_id.email_size}");
            }
            if (!trimmedValue.matches(EMAIL_REGEX)) {
                return addViolation(context, "{validation.login_id.email_invalid}");
            }
            return true;
        }

        if (trimmedValue.matches(PHONE_NUMBER_REGEX)) {
            if (trimmedValue.length() != phoneNumberSize || !trimmedValue.startsWith("0")) {
                return addViolation(context, "{validation.login_id.phone_invalid}");
            }
            return true;
        }

        if (!trimmedValue.matches(USERNAME_REGEX)) {
            return addViolation(context, "{validation.login_id.username_invalid}");
        }
        if (trimmedValue.length() < usernameMin || trimmedValue.length() > usernameMax) {
            return addViolation(context, "{validation.login_id.username_size}");
        }
        return true;
    }

    private boolean addViolation(ConstraintValidatorContext context, String messageTemplate) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(messageTemplate)
                .addConstraintViolation();
        return false;
    }


}
