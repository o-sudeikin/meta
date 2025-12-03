package com.telxira.smsportal.meta.core.require;

public interface BannedCountryRepository {

    boolean isPricingBannedForCountry(int callingCode, String businessAccountId);
}
