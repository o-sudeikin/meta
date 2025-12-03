package com.telxira.smsportal.pricing.adapter.inbound.internal;

import com.telxira.smsportal.common.core.port.ActivePricingClient;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.RetrieveActivePricingForCountryQuery;
import com.telxira.smsportal.pricing.core.usecase.CheckPricingActiveForCountryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class ActivePricingFacade implements ActivePricingClient {

    private final CheckPricingActiveForCountryUseCase checkPricingActiveForCountryUseCase;

    @Override
    public boolean isPricingActiveForCountry(int callingCode, String businessAccountId) {
        var query = new RetrieveActivePricingForCountryQuery(new Country(callingCode), businessAccountId);

        return checkPricingActiveForCountryUseCase.isPricingActiveForCountry(query);
    }
}
