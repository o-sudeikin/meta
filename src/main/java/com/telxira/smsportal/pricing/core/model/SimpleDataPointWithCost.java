package com.telxira.smsportal.pricing.core.model;

import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link MessageDailyPricedDataPoint} instead
 */
@Deprecated(forRemoval = true)
public record SimpleDataPointWithCost(
        LocalDate date,
        long count,
        ConversationCategory category,
        DialCodeDto dialCode,
        BigDecimal price
) {}
