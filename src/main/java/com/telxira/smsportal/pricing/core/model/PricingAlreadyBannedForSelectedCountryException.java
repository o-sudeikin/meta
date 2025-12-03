package com.telxira.smsportal.pricing.core.model;

public class PricingAlreadyBannedForSelectedCountryException extends RuntimeException {

    public PricingAlreadyBannedForSelectedCountryException(Country country, String businessAccountId) {
        super("Country [%s] has already been banned from getting pricing setup for business account ID [%s]"
                .formatted(country, businessAccountId));
    }
}
