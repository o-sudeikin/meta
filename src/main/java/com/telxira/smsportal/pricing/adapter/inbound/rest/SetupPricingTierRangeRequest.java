package com.telxira.smsportal.pricing.adapter.inbound.rest;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.TiersSchedule;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;
import java.util.Map;

public record SetupPricingTierRangeRequest(
        @NotNull List<Country> countries,
        @NotNull Map<PricingTierCategory, List<TierRangeData>> tierRangeData,
        TiersSchedule schedule) {
    public record TierRangeData(
            @NotBlank String name,
            @PositiveOrZero Long lower,
            Long upper,
            @NotNull Boolean useUpperMax) {
    }
}