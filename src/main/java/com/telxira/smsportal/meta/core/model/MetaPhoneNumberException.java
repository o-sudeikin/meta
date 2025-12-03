package com.telxira.smsportal.meta.core.model;

import feign.FeignException;
import lombok.Getter;

@Getter
public class MetaPhoneNumberException extends RuntimeException {

    private static final String ERROR_MESSAGE = "Encountered a problem fetching WhatsApp analytics data for account [%s]";
    private final String accountExternalId;

    public MetaPhoneNumberException(String accountExternalId, Exception e) {
        super(compileErrorMessage(accountExternalId, e));
        this.accountExternalId = accountExternalId;
    }

    private static String compileErrorMessage(String accountExternalId, Exception e) {
        if (e instanceof FeignException) {
            return compileErrorMessage(accountExternalId, (FeignException) e);
        } else if (e.getCause() instanceof FeignException) {
            return compileErrorMessage(accountExternalId, (FeignException) e.getCause());
        } else {
            return ERROR_MESSAGE.formatted(accountExternalId);
        }
    }

    private static String compileErrorMessage(String accountExternalId, FeignException e) {
        return ERROR_MESSAGE.formatted(accountExternalId) + "; WhatsApp responded with status code [" + e.status() + "]";
    }
}
