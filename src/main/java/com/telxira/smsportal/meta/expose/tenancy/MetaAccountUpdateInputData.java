package com.telxira.smsportal.meta.expose.tenancy;

import java.util.List;

public record MetaAccountUpdateInputData(
        String name,
        String metaAppId,
        String accessToken,
        List<MetaPhoneNumberData> phoneNumbers
) {
}
