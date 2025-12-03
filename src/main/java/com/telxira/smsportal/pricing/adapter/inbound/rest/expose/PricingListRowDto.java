package com.telxira.smsportal.pricing.adapter.inbound.rest.expose;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Builder
public record PricingListRowDto(
        Long id,
        Country country,
        String countryName,
        BigDecimal marketingPrice,
        BigDecimal utilityPrice,
        BigDecimal authenticationPrice,
        BigDecimal authInternationalPrice,
        BigDecimal servicePrice,
        Map<PricingTierCategory, List<PricingTierDto>> tiers,
        LocalDate startDate,
        LocalDate endDate,
        Boolean isBlocked,
        String updateReason,
        PeriodCategory periodCategory

) {

    public static PricingListRowDto from(Pricing entity, String countryName, @NotNull Boolean isBlocked) {
        return PricingListRowDto.builder()
                .id(entity.getId())
                .country(entity.getCountry())
                .countryName(countryName)
                .marketingPrice(entity.getPrice().marketingPrice())
                .utilityPrice(entity.getPrice().utilityPrice())
                .authenticationPrice(entity.getPrice().authenticationPrice())
                .authInternationalPrice(entity.getPrice().authInternationalPrice())
                .servicePrice(entity.getPrice().servicePrice())
                .tiers(PricingTierDto.buildTierMap(entity.getPricingTiers(), entity.getSchedule().startDate()))
                .startDate(entity.getSchedule().startDate())
                .endDate(entity.getSchedule().endDate())
                .isBlocked(isBlocked)
                .updateReason(entity.getUpdateReason())
                .periodCategory(assignePeriodCategory(entity.getSchedule().startDate(), entity.getSchedule().endDate(), LocalDate.now()))
                .build();
    }

    static PeriodCategory assignePeriodCategory(@NotNull LocalDate startDate, LocalDate endDate, @NotNull LocalDate referenceDatePoint) {
        if (endDate == null) {
            return !referenceDatePoint.isBefore(startDate) ? PeriodCategory.ACTIVE : PeriodCategory.FUTURE;
        }
        if (referenceDatePoint.isAfter(startDate) && referenceDatePoint.isBefore(endDate) || referenceDatePoint.isEqual(startDate) || referenceDatePoint.isEqual(endDate)) {
            return PeriodCategory.ACTIVE;
        } else if (referenceDatePoint.isAfter(endDate)) {
            return PeriodCategory.PAST;
        } else {
            return PeriodCategory.FUTURE;
        }
    }

}
