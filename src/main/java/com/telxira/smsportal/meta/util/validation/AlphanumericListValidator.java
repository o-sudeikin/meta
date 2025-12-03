package com.telxira.smsportal.meta.util.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;
import java.util.regex.Pattern;

public class AlphanumericListValidator implements ConstraintValidator<AlphanumericList, List<String>> {
    private static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile("^[a-zA-Z0-9]+$");

    @Override
    public boolean isValid(List<String> value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        return value.stream().allMatch(s ->
                s != null && ALPHANUMERIC_PATTERN.matcher(s).matches()
        );
    }
}
