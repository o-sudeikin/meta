package com.telxira.smsportal.pricing.adapter.inbound.rest;

import java.math.BigDecimal;

public record PricingTierRequest(
        String name,
        BigDecimal price
) {
}