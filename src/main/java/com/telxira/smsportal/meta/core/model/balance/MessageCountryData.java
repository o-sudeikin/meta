package com.telxira.smsportal.meta.core.model.balance;

import com.telxira.smsportal.pricing.core.model.MessageCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;

import java.math.BigDecimal;
import java.util.Map;

public record MessageCountryData(Map<MessageCategory, CategoryData> defaultCategories,
                                 Map<PricingTierCategory, CategoryData> tiers) {

    public BigDecimal getDefaultCategoriesTotalCostPerCountry() {

        return defaultCategories.values().stream()
                .map(category -> category.getUnitCost().multiply(BigDecimal.valueOf(category.getAmount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalCostTiers() {
        return tiers.values().stream()
                .map(category -> category.getUnitCost().multiply(BigDecimal.valueOf(category.getAmount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
