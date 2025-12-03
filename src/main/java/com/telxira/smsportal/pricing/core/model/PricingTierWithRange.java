package com.telxira.smsportal.pricing.core.model;

import java.math.BigDecimal;

public record PricingTierWithRange(
        String name,
        BigDecimal price,
        Long lower,
        Long upper
) {
}
