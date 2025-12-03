package com.telxira.smsportal.meta.outbound.internal;

import com.telxira.smsportal.common.core.port.BannedCountryClient;
import com.telxira.smsportal.meta.core.require.BannedCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class PricingBannedCountryRepository implements BannedCountryRepository {

    private final BannedCountryClient bannedCountryClient;

    @Override
    public boolean isPricingBannedForCountry(int callingCode, String businessAccountId) {
        return bannedCountryClient.isPricingBannedForCountry(callingCode, businessAccountId);
    }
}
