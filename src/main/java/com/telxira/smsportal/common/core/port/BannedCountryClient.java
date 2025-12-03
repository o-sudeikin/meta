package com.telxira.smsportal.common.core.port;

public interface BannedCountryClient {

    boolean isPricingBannedForCountry(int callingCode, String businessAccountId);
}
