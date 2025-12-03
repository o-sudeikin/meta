package com.telxira.smsportal.pricing.adapter.inbound.rest.expose;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Builder
public record PricingListDto(
        Long id,
        Country country,
        BigDecimal marketingPrice,
        BigDecimal utilityPrice,
        BigDecimal authenticationPrice,
        BigDecimal authInternationalPrice,
        BigDecimal servicePrice,
        Map<PricingTierCategory, List<PricingTierDto>> tiers,
        LocalDate startDate,
        LocalDate endDate

) {
    public static PricingListDto from(Pricing entity) {
        return PricingListDto.builder()
                .id(entity.getId())
                .country(entity.getCountry())
                .marketingPrice(entity.getPrice().marketingPrice())
                .utilityPrice(entity.getPrice().utilityPrice())
                .authenticationPrice(entity.getPrice().authenticationPrice())
                .authInternationalPrice(entity.getPrice().authInternationalPrice())
                .servicePrice(entity.getPrice().servicePrice())
                .tiers(PricingTierDto.buildTierMap(entity.getPricingTiers(), entity.getSchedule().startDate()))
                .startDate(entity.getSchedule().startDate())
                .endDate(entity.getSchedule().endDate())
                .build();
    }


}
