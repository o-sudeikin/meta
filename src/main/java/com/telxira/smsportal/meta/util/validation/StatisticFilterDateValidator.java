package com.telxira.smsportal.meta.util.validation;

import com.telxira.smsportal.meta.expose.StatisticsCountFilters;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.temporal.ChronoUnit;

public class StatisticFilterDateValidator implements ConstraintValidator<ValidDateStatisticFilter, StatisticsCountFilters> {
    private int maxRangeDays;

    @Override
    public void initialize(ValidDateStatisticFilter constraintAnnotation) {
        this.maxRangeDays = constraintAnnotation.maxRangeDays();
    }

    @Override
    public boolean isValid(StatisticsCountFilters value, ConstraintValidatorContext context) {
        if (value.getFrom() == null || value.getTo() == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Both 'from' and 'to' dates must not be null")
                    .addConstraintViolation();
            return false;
        }
        long range = ChronoUnit.DAYS.between(value.getFrom(), value.getTo());
        return range <= maxRangeDays;
    }
}
