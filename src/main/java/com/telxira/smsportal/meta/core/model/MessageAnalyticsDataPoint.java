package com.telxira.smsportal.meta.core.model;

import com.telxira.smsportal.pricing.core.model.MessageCategory;

import java.math.BigDecimal;
import java.time.Instant;

public record MessageAnalyticsDataPoint(
        Instant start,
        Instant end,
        String phoneNumber,
        String country,
        String tier,
        PricingType pricingType,
        MessageCategory pricingCategory,
        Long volume,
        BigDecimal cost
) {
}
