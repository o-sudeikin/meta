package com.telxira.smsportal.meta.core.model.balance;

import com.telxira.smsportal.meta.expose.ConversationCategory;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link MessageDailyData} instead
 */
@Deprecated(forRemoval = true)
public record DailyData(Map<String, CountryData> countries) {

    public BigDecimal getTotalCostPerDay() {
        return countries.values().stream()
                .map(CountryData::getTotalCostPerCountry)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getMarketing() {
        return getSum(ConversationCategory.MARKETING);
    }

    public long getService() {
        return getSum(ConversationCategory.SERVICE);
    }

    public long getAuthentication() {
        return getSum(ConversationCategory.AUTHENTICATION);
    }

    public long getUtility() {
        return getSum(ConversationCategory.UTILITY);
    }

    private long getSum(ConversationCategory conversationCategory) {
        return countries.values().stream()
                .map(country -> country.categories().get(conversationCategory))
                .filter(Objects::nonNull)
                .mapToLong(CategoryData::getAmount)
                .sum();
    }
}
