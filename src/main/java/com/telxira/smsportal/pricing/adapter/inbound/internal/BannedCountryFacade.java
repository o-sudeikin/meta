package com.telxira.smsportal.pricing.adapter.inbound.internal;

import com.telxira.smsportal.common.core.port.BannedCountryClient;
import com.telxira.smsportal.pricing.core.model.CheckCountryBannedFromPricingQuery;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.usecase.CheckCountryBannedFromPricingUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BannedCountryFacade implements BannedCountryClient {

    private final CheckCountryBannedFromPricingUseCase checkCountryBannedFromPricingUseCase;

    @Override
    public boolean isPricingBannedForCountry(int countryCode, String businessAccountId) {
        var query = new CheckCountryBannedFromPricingQuery(new Country(countryCode), businessAccountId);

        return checkCountryBannedFromPricingUseCase.isCountryBannedFromPricing(query);
    }
}
