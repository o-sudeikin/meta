package com.telxira.smsportal.meta.outbound.internal;

import com.telxira.smsportal.common.core.port.ActivePricingClient;
import com.telxira.smsportal.meta.core.require.ActivePricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
class PricingActivePricingRepository implements ActivePricingRepository {

    private final ActivePricingClient activePricingClient;

    @Override
    public boolean isPricingActiveForCountry(int callingCode, String businessAccountId) {
        return activePricingClient.isPricingActiveForCountry(callingCode, businessAccountId);
    }
}
