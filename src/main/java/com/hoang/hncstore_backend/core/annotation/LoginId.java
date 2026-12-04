package com.hoang.hncstore_backend.core.annotation;

import com.hoang.hncstore_backend.core.annotation.impl.LoginIdValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LoginIdValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginId {

    String message() default "Invalid login information.";

    int usernameMin() default 5;

    int usernameMax() default 50;

    int phoneNumberSize() default 10;

    int emailMax() default 254;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
