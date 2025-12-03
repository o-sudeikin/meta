package com.telxira.smsportal.pricing.core.service;

import com.telxira.smsportal.pricing.core.model.PricingTierRangeException;

public class PricingTierRangeValidator {

    public static boolean validate(Long lower, Long upper, Boolean isUpperMax) {
        if (upper == null && (isUpperMax == null || !isUpperMax)) {
            throw new PricingTierRangeException("Upper can be null only if isUpperMax is true");
        }

        assert lower != null;
        if (upper != null && lower >= upper) {
            throw new PricingTierRangeException("Lower must be less than upper");
        }
        return true;
    }
}
