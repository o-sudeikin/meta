package com.telxira.smsportal.meta.core.model.balance;

import com.telxira.smsportal.pricing.core.model.MessageCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static com.telxira.smsportal.pricing.core.model.MessageCategory.*;

public record MessageDailyData(Map<String, MessageCountryData> countries) {
    public BigDecimal getTotalCostPerDay() {
        return countries.values().stream()
                .map(data -> data.getDefaultCategoriesTotalCostPerCountry().add(data.getTotalCostTiers()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getMarketing() {
        return getSum(MARKETING);
    }

    public long getService() {
        return getSum(SERVICE);
    }

    public long getAuthentication() {
        return getSum(AUTHENTICATION);
    }

    public long getAuthenticationInternational() {
        return getSum(AUTHENTICATION_INTERNATIONAL);
    }

    public long getUtility() {
        return getSum(UTILITY);
    }

    private long getSum(MessageCategory category) {
        return countries.values().stream()
                .mapToLong(data -> getAmountFromCategory(data.defaultCategories().get(category)) +
                        getTierCategoryAmount(data, category))
                .sum();
    }

    private long getAmountFromCategory(CategoryData categoryData) {
        return Optional.ofNullable(categoryData)
                .map(CategoryData::getAmount)
                .orElse(0L);
    }

    private long getTierCategoryAmount(MessageCountryData data, MessageCategory category) {
        return PricingTierCategory.from(category.getCode())
                .map(tierCategory -> data.tiers().get(tierCategory))
                .map(this::getAmountFromCategory)
                .orElse(0L);
    }


}
