package com.telxira.smsportal.pricing.core.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public record SetupPricingCommand(
        @NotNull String businessAccountId,
        @Valid List<Country> countries,
        @Valid MessageCategoryDefaultPrice price,
        @Valid Map<PricingTierCategory, List<PricingTierEntry>> tiers,
        @Valid PricingSchedule schedule) {
}
