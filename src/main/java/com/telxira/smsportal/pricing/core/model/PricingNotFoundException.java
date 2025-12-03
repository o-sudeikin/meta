package com.telxira.smsportal.pricing.core.model;

public class PricingNotFoundException extends RuntimeException {

    public PricingNotFoundException(Long id) {
        super("Could not find pricing [%s]".formatted(id));
    }
}
