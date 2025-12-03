package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.BannedCountry;
import com.telxira.smsportal.pricing.core.model.RetrieveAllBannedCountriesQuery;
import com.telxira.smsportal.pricing.core.port.outbound.BannedCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RetrieveAllCountriesBannedFromPricingUseCase {

    private final BannedCountryRepository bannedCountryRepository;

    public List<BannedCountry> retrieveAllCountriesBannedFromPricing(RetrieveAllBannedCountriesQuery query) {
        return bannedCountryRepository.findAll(query);
    }
}
