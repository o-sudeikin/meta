package com.telxira.smsportal.pricing.adapter.inbound.rest.expose;

import java.time.LocalDate;
import java.util.Set;

public record PricingTierRangeQueryParams(
        Set<Integer> callingCodes,
        LocalDate validFrom,
        LocalDate validTo
) {

}