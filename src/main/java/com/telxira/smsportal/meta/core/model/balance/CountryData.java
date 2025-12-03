package com.telxira.smsportal.meta.core.model.balance;

import com.telxira.smsportal.meta.expose.ConversationCategory;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link MessageCountryData} instead
 */
@Deprecated(forRemoval = true)
public record CountryData(Map<ConversationCategory, CategoryData> categories) {

    public BigDecimal getTotalCostPerCountry() {

        return categories.values().stream()
                .map(category -> category.getUnitCost().multiply(BigDecimal.valueOf(category.getAmount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
