package com.telxira.smsportal.pricing.adapter.inbound.rest.expose;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.telxira.smsportal.pricing.core.model.PricingTier;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.model.PricingTierRangeException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PricingTierDto(
        PricingTierCategory category,
        String name,
        Long lower,
        Long upper,
        Boolean useUpperMax,
        BigDecimal price
) {

    public static Map<PricingTierCategory, List<PricingTierDto>> buildTierMap(List<PricingTier> tiers, LocalDate date) {
        if (tiers == null || tiers.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<PricingTierCategory, List<PricingTier>> tierMap = tiers.stream()
                .collect(Collectors.groupingBy(pricingTier -> {
                    PricingTierRange activeRange = pricingTier.getActiveRange(date).orElseThrow(() ->
                            new PricingTierRangeException("Can't find tier range for tier ID = " + pricingTier.getId() +
                                    ", pricing (ID =  " + pricingTier.getPricing().getId() +
                                    ", country =" + pricingTier.getPricing().getCountry().callingCode() +") for date " + date));
                    return activeRange.getCategory();
                }));

        return tierMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(entity -> {
                                    PricingTierRange activeRange = entity.getActiveRange(date).orElseThrow(() -> new PricingTierRangeException("Can't find tier range"));
                                    return new PricingTierDto(
                                            activeRange.getCategory(),
                                            activeRange.getName(),
                                            activeRange.getLower(),
                                            activeRange.getUpper(),
                                            activeRange.getUseUpperMax(),
                                            entity.getPrice());
                                })
                                .toList()
                ));
    }
}
