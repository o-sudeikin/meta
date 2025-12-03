package com.telxira.smsportal.meta.expose.tenancy;

import com.telxira.smsportal.meta.core.model.ChannelType;

import java.util.List;
import java.util.UUID;

public record MetaAccountInputData(
        UUID tenantId,
        ChannelType channel,
        String name,
        String businessAccountId,
        String accessToken,
        String webhookVerifyToken,
        String appId,
        String metaAppId,
        List<MetaPhoneNumberData> phoneNumbers,
        MetaAccountStatus status,
        Boolean isDisabled,
        Boolean isCreditLineShared
) {
    // empty by design
}