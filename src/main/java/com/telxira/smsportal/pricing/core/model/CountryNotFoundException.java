package com.telxira.smsportal.pricing.core.model;

public class CountryNotFoundException extends RuntimeException {

    public CountryNotFoundException(String country) {
        super("Could not find country [%s]".formatted(country));
    }
}
