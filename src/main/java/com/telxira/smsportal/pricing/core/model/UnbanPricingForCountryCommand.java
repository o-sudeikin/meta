package com.telxira.smsportal.pricing.core.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record UnbanPricingForCountryCommand(
        @Valid Country country,
        @NotNull String businessAccountId) {
}
