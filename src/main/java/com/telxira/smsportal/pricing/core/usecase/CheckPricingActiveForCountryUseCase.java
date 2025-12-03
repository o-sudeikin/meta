package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.RetrieveActivePricingForCountryQuery;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CheckPricingActiveForCountryUseCase {

    private final PricingRepository pricingRepository;

    public boolean isPricingActiveForCountry(RetrieveActivePricingForCountryQuery query) {
        return pricingRepository.findActivePricingByCountry(query).isPresent();
    }
}
