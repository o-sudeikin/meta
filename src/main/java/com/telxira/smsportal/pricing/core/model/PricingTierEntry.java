package com.telxira.smsportal.pricing.core.model;

import java.math.BigDecimal;

public record PricingTierEntry(
        String name,
        BigDecimal price
) {
}
