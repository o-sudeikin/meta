package com.telxira.smsportal.common.core.port;

public interface ActivePricingClient {

    boolean isPricingActiveForCountry(int callingCode, String businessAccountId);
}
