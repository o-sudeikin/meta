package com.telxira.smsportal.meta.core.model;

import lombok.Getter;

import java.util.Arrays;

public enum PricingType {
    FREE_CUSTOMER_SERVICE("free_customer_service"),
    FREE_ENTRY_POINT("free_entry_point"),
    REGULAR("regular");

    @Getter
    private final String value;

    PricingType(String value) {
        this.value = value;
    }

    public boolean isFree() {
        return this == FREE_CUSTOMER_SERVICE || this == FREE_ENTRY_POINT;
    }

    public static PricingType from(String value) {
        return Arrays.stream(values())
                .filter(pt -> pt.getValue().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown pricing type = " + value));
    }
}
