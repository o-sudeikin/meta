package com.telxira.smsportal.pricing.core.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public record UpdatePricingCommand(
        @NotNull Long id,
        @Valid MessageCategoryDefaultPrice price,
        @Valid PricingSchedule schedule,
        @Valid Map<PricingTierCategory, List<PricingTierEntry>> tiers,
        @NotBlank String updateReason) {
}
