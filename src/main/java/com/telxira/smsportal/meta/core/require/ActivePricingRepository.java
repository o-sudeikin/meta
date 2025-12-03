package com.telxira.smsportal.meta.core.require;

public interface ActivePricingRepository {

    boolean isPricingActiveForCountry(int callingCode, String businessAccountId);
}
