package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingAlreadyScheduledForGivenPeriodException;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PersistPriceUseCase {

    private final PricingRepository pricingRepository;
    private final PricingScheduleConflictDetectionService pricingScheduleConflictDetectionService;

    Pricing save(Pricing pricing) {
        Pricing saved = pricingRepository.save(pricing);
        verifyNoConflictingPricing(saved);
        return saved;
    }

    private void verifyNoConflictingPricing(Pricing pricing) {
        boolean pricingOverlaps = pricingScheduleConflictDetectionService.isPricingScheduleConflicting(pricing);
        if (pricingOverlaps) {
            throw new PricingAlreadyScheduledForGivenPeriodException(
                    pricing.getCountry(), pricing.getBusinessAccountId());
        }
    }
}
