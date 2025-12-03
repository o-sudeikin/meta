package com.telxira.smsportal.pricing.core.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

@JsonFormat(shape = JsonFormat.Shape.STRING)
@Getter
@RequiredArgsConstructor
public enum PricingTierCategory {
    UTILITY("UTILITY"),
    AUTHENTICATION("AUTHENTICATION"),
    AUTHENTICATION_INTERNATIONAL("AUTHENTICATION_INTERNATIONAL");

    private final String value;

    public static Optional<PricingTierCategory> from(String strValue) {
        return Arrays.stream(values())
                .filter(category -> category.value.equalsIgnoreCase(strValue))
                .findFirst();
    }
}
