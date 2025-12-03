package com.telxira.smsportal.pricing.adapter.inbound.rest.expose;

import com.telxira.smsportal.pricing.core.model.PricingTierCategory;
import com.telxira.smsportal.pricing.core.model.PricingTierRange;
import com.telxira.smsportal.pricing.core.model.TiersSchedule;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record PricingTierRangeDto(
        Long id,
        Integer callingCode,
        String name,
        Long lower,
        Long upper,
        Boolean useUpperMax,
        PricingTierCategory category,
        TierRangeStatus status,
        TiersSchedule schedule) {

    public static PricingTierRangeDto from(PricingTierRange entity) {
        return PricingTierRangeDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .callingCode(entity.getCountry().callingCode())
                .lower(entity.getLower())
                .upper(entity.getUpper())
                .useUpperMax(entity.getUseUpperMax())
                .category(entity.getCategory())
                .status(assigneeTierRangeStatus(entity.getSchedule().validFrom(), entity.getSchedule().validTo()))
                .schedule(entity.getSchedule())
                .build();
    }

    public static TierRangeStatus assigneeTierRangeStatus(@NotNull LocalDate validFrom, LocalDate validTo) {
        LocalDate referenceDatePoint = LocalDate.now();
        if (validTo == null) {
            return !referenceDatePoint.isBefore(validFrom) ? TierRangeStatus.ACTIVE : TierRangeStatus.FUTURE;
        }
        if (referenceDatePoint.isAfter(validFrom) && referenceDatePoint.isBefore(validTo)
                || referenceDatePoint.isEqual(validFrom) || referenceDatePoint.isEqual(validTo)) {
            return TierRangeStatus.ACTIVE;
        } else if (referenceDatePoint.isAfter(validTo)) {
            return TierRangeStatus.PAST;
        } else {
            return TierRangeStatus.FUTURE;
        }
    }

}
