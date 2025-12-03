package com.telxira.smsportal.meta.util.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StatisticFilterDateValidator.class)
public @interface ValidDateStatisticFilter {
    int maxRangeDays() default 90;

    String message() default "The date range must not exceed {maxRangeDays} days";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
