package com.example.LabAPI.util;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = Mp3Validator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidMp3 {
    String message() default "The URL must point to a file in .mp3 format.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}