package com.telxira.smsportal.pricing.core.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
/**
 * Deprecated since Meta introduced new pricing analytics. Use {@link MessageCategoryDefaultPrice} instead
 */
@Deprecated(forRemoval = true)
public record ConversationCategoryPrice(
        @NotNull @PositiveOrZero BigDecimal marketingPrice,
        @NotNull @PositiveOrZero BigDecimal utilityPrice,
        @NotNull @PositiveOrZero BigDecimal authenticationPrice,
        @NotNull @PositiveOrZero BigDecimal authInternationalPrice,
        @NotNull @PositiveOrZero BigDecimal servicePrice) {

    public BigDecimal getCategoryPrice(String category) {
        return switch (category) {
            case "MARKETING" -> this.marketingPrice();
            case "UTILITY" -> this.utilityPrice();
            case "SERVICE" -> this.servicePrice();
            case "AUTHENTICATION" -> this.authenticationPrice();
            case "AUTHENTICATION_INTERNATIONAL" -> this.authInternationalPrice();
            default -> throw new IllegalArgumentException("Unknown conversation category: " + category);
        };
    }

}
