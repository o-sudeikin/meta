package com.telxira.smsportal.pricing.core.model.validator;

import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;


class DateRangeValidatorTest {

    @Test
    void shouldAcceptTheSameDay(){
        new PricingSchedule(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 1));
    }

    @Test
    void shouldNotAcceptEndDateBeforeStartDate(){
        assertThrows(IllegalArgumentException.class, () ->
                new PricingSchedule(LocalDate.of(2025, 1, 1), LocalDate.of(2024, 1, 1))
        );
    }

    @Test
    void shouldAcceptStartDateAfterEndDate(){
        new PricingSchedule(LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 1));
    }

    @Test
    void shouldAcceptStartDateWithoutEndDate(){
        new PricingSchedule(LocalDate.of(2025, 1, 1), null);
    }

    @Test
    void shouldNotAcceptNullStartDate(){
        assertThrows(IllegalArgumentException.class, () ->
                new PricingSchedule(null, LocalDate.of(2024, 1, 1))
        );
    }

}