package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.model.RetrieveAllPricingByCountryQuery;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
class PricingScheduleConflictDetectionService {

    private final PricingRepository pricingRepository;

    public boolean isPricingScheduleConflicting(Pricing pricing) {
        var query = new RetrieveAllPricingByCountryQuery(pricing.getCountry(), pricing.getBusinessAccountId());
        List<Pricing> existingPricings = pricingRepository.findAll(query).stream().filter(p -> {
            if (p.getId() == null){
                return true;
            }
            return !p.getId().equals(pricing.getId());
        }).toList();


        return existingPricings.stream()
                .anyMatch(existingPricing -> arePricingSchedulesOverlapping(pricing, existingPricing));
    }

    private boolean arePricingSchedulesOverlapping(Pricing one, Pricing another) {
        return arePricingSchedulesOverlapping(one.getSchedule(), another.getSchedule())
                || arePricingSchedulesOverlapping(another.getSchedule(), one.getSchedule());
    }

    private boolean arePricingSchedulesOverlapping(PricingSchedule one, PricingSchedule another) {
        if (another.endDate() == null && one.endDate() == null) {
            return true;
        }
        if (one.endDate() == null){
            return  (one.startDate().isBefore(another.endDate()) || one.startDate().isEqual(another.endDate()));
        }
        if (another.endDate() == null){
            return  (another.startDate().isBefore(one.endDate()) || another.startDate().isEqual(one.endDate()));
        }
        return (one.startDate().isBefore(another.endDate()) || one.startDate().isEqual(another.endDate()))
                && (another.startDate().isBefore(one.endDate()) || another.startDate().isEqual(one.endDate()));
    }
}
