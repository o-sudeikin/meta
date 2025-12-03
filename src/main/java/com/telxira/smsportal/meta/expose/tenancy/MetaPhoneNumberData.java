package com.telxira.smsportal.meta.expose.tenancy;

public record MetaPhoneNumberData(
        String name,
        String phoneNumber,
        String phoneNumberId,
        Boolean isActive,
        String metaStatus,
        String pin
) {
    // empty by design
}
