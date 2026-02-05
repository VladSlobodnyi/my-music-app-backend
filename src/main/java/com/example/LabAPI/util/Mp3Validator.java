package com.example.LabAPI.util;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class Mp3Validator implements ConstraintValidator<ValidMp3, String> {
    @Override
    public boolean isValid(String url, ConstraintValidatorContext context) {
        if (url == null || url.isEmpty()) return true; 
        return url.toLowerCase().endsWith(".mp3");
    }
}