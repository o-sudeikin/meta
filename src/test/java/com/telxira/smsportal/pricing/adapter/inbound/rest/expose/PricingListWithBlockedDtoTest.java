package com.telxira.smsportal.pricing.adapter.inbound.rest.expose;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PricingListWithBlockedDtoTest {

    @Test
    void shouldReturnWhenRangeIsClosed(){
        LocalDate startDate = LocalDate.of(2025, 1, 15);
        LocalDate endDate = LocalDate.of(2025, 1, 20);

        assertEquals(PeriodCategory.ACTIVE, PricingListRowDto.assignePeriodCategory(startDate, endDate, LocalDate.of(2025, 1, 15)));
        assertEquals(PeriodCategory.ACTIVE, PricingListRowDto.assignePeriodCategory(startDate, endDate, LocalDate.of(2025, 1, 17)));
        assertEquals(PeriodCategory.ACTIVE, PricingListRowDto.assignePeriodCategory(startDate, endDate, LocalDate.of(2025, 1, 20)));

        assertEquals(PeriodCategory.FUTURE, PricingListRowDto.assignePeriodCategory(startDate, endDate, LocalDate.of(2025, 1, 14)));
        assertEquals(PeriodCategory.PAST, PricingListRowDto.assignePeriodCategory(startDate, endDate, LocalDate.of(2025, 1, 21)));

    }

    @Test
    void shouldReturnWhenRangeIsOpen(){
        LocalDate startDate = LocalDate.of(2025, 1, 15);

        assertEquals(PeriodCategory.ACTIVE, PricingListRowDto.assignePeriodCategory(startDate, null, LocalDate.of(2025, 1, 15)));
        assertEquals(PeriodCategory.ACTIVE, PricingListRowDto.assignePeriodCategory(startDate, null, LocalDate.of(2025, 1, 17)));
        assertEquals(PeriodCategory.ACTIVE, PricingListRowDto.assignePeriodCategory(startDate, null, LocalDate.of(2025, 1, 20)));

        assertEquals(PeriodCategory.FUTURE, PricingListRowDto.assignePeriodCategory(startDate, null, LocalDate.of(2025, 1, 14)));
    }
}