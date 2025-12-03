package com.telxira.smsportal.pricing.core.model;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@NotNull
public record PricingSchedule(@Future LocalDate startDate, @Future LocalDate endDate) {

    public PricingSchedule {
        if (startDate == null) {
            throw new IllegalArgumentException("Start date cannot be null");
        }
        if (endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
    }

}
