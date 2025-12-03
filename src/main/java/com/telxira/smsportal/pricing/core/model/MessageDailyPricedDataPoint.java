package com.telxira.smsportal.pricing.core.model;

import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.DialCodeDto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MessageDailyPricedDataPoint(
        LocalDate date,
        long volume,
        MessageCategory defaultCategory,
        PricingTierCategory tierCategory,
        String tierName,
        DialCodeDto dialCode,
        BigDecimal price
) {
}
