package com.telxira.smsportal.pricing.core.model;

public class PricingAlreadyScheduledForGivenPeriodException extends RuntimeException {

    public PricingAlreadyScheduledForGivenPeriodException(Country country, String businessAccountId) {
        super("Pricing has already been scheduled for country [%s] and business account [%s] in the given period"
                .formatted(country, businessAccountId));
    }
}
