package com.telxira.smsportal.pricing.core.model;

public class UnmodifiablePriceException extends RuntimeException {

    public UnmodifiablePriceException() {
        super("Modification of the price is not allowed.");
    }
}
