package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.CheckCountryBannedFromPricingQuery;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CheckCountryBannedFromPricingUseCase {

    private final BannedCountryRepository bannedCountryRepository;

    public boolean isCountryBannedFromPricing(CheckCountryBannedFromPricingQuery query) {
        return bannedCountryRepository.existsForCountry(query);
    }
}
