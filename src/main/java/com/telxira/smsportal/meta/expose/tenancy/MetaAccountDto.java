package com.telxira.smsportal.meta.expose.tenancy;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record MetaAccountDto(

        @Schema(description = "Tenant ID", example = "00000000-0000-0000-0000-000000000000")
        UUID tenantId,
        @Schema(description = "Business account ID for WhatsApp | Page ID for Messenger | Instagram ID for Instagram", example = "00000000000000")
        String businessAccountId,
        @Schema(description = "Created time", example = "2023-12-18T13:06:17.411563400Z")
        Instant createdAt,
        @Schema(description = "Last update time", example = "2023-12-18T13:06:17.411563400Z")
        Instant updatedAt,
        @Schema(description = "Is account disabled?", example = "true")
        boolean isDisabled,
        @Schema(description = "Meta Channel type", example = "WHATSAPP,MESSENGER,INSTAGRAM")
        ChannelType channel,
        @Schema(description = "Account display name", example = "Example name")
        String name,
        @Schema(description = "App ID ", example = "000000000000000")
        String appId,
        @Schema(description = "Meta appId ID", example = "00000000000000")
        String metaAppId,
        @Schema(description = "List of phone numbers associated with this account")
        List<MetaPhoneNumberDto> phoneNumbers

) {

    public static MetaAccountDto from(MetaAccount from) {
        return fromWithPhoneNumber(from, List.of());
    }

    public static MetaAccountDto from(MetaPhoneNumber from) {
        MetaAccount account = from.account();
        return MetaAccountDto.builder()
                .businessAccountId(account.businessAccountId())
                .createdAt(account.createdAt())
                .updatedAt(account.updatedAt())
                .isDisabled(account.isDisabled())
                .channel(account.channel())
                .name(account.name())
                .appId(account.appId())
                .metaAppId(account.metaAppId())
                .tenantId(account.tenant().getExternalId())
                .build();
    }

    public static MetaAccountDto fromWithPhoneNumber(MetaAccount from, List<MetaPhoneNumberDto> phoneNumbers) {
        return MetaAccountDto.builder()
                .businessAccountId(from.businessAccountId())
                .createdAt(from.createdAt())
                .updatedAt(from.updatedAt())
                .isDisabled(from.isDisabled())
                .channel(from.channel())
                .name(from.name())
                .appId(from.appId())
                .metaAppId(from.metaAppId())
                .tenantId(from.tenant().getExternalId())
                .phoneNumbers(phoneNumbers)
                .build();
    }
}
