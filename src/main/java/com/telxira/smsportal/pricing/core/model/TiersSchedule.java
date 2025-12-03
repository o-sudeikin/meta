package com.telxira.smsportal.pricing.core.model;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@NotNull
public record TiersSchedule(@Future LocalDate validFrom, @Future LocalDate validTo) {

    public TiersSchedule {
        if (validFrom == null) {
            throw new IllegalArgumentException("Valid from date cannot be null");
        }
        if (validTo != null && validFrom.isAfter(validTo)) {
            throw new IllegalArgumentException("Valid from date must be before or equal to valid to date");
        }
    }

}
