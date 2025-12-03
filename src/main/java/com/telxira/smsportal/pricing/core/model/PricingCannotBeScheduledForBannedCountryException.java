package com.telxira.smsportal.pricing.core.model;

public class PricingCannotBeScheduledForBannedCountryException extends RuntimeException {

    public PricingCannotBeScheduledForBannedCountryException(Country country, String businessAccountId) {
        super("Pricing cannot be scheduled for country [%s] and business account [%s] since that country is banned"
                .formatted(country, businessAccountId));
    }
}
