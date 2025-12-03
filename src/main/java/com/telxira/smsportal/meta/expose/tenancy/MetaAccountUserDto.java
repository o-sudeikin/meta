package com.telxira.smsportal.meta.expose.tenancy;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record MetaAccountUserDto(
        @Schema(description = "Account ID", example = "00000000-0000-0000-0000-000000000000")
        String id,
        @Schema(description = "Tenant ID", example = "00000000-0000-0000-0000-000000000000")
        UUID tenantId,
        @Schema(description = "Business account ID for WhatsApp | Page ID for Messenger | Instagram ID for Instagram", example = "00000000000000")
        String businessAccountId,
        @Schema(description = "From phone number ID for WhatsApp | Page ID for Messenger | Instagram ID for Instagram", example = "00000000000000")
        String source,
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
        @Schema(description = "Meta Account Status", example = "ACTIVE")
        MetaAccountStatus status,
        @Schema(description = "List of phone numbers associated with this account")
        List<MetaPhoneNumberDto> phoneNumbers
) {

    public static MetaAccountUserDto from(MetaAccount from) {
        return fromWithPhoneNumbers(from, List.of());
    }

    public static MetaAccountUserDto fromWithPhoneNumbers(MetaAccount from, List<MetaPhoneNumberDto> phoneNumbers) {
        return MetaAccountUserDto.builder()
                .id(from.businessAccountId())
                .businessAccountId(from.businessAccountId())
                .createdAt(from.createdAt())
                .updatedAt(from.updatedAt())
                .isDisabled(from.isDisabled())
                .channel(from.channel())
                .name(from.name())
                .appId(from.appId())
                .metaAppId(from.metaAppId())
                .tenantId(from.tenant().getExternalId())
                .status(from.status())
                .phoneNumbers(phoneNumbers)
                .build();
    }
}
