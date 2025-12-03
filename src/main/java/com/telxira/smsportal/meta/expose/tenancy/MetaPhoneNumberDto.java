package com.telxira.smsportal.meta.expose.tenancy;

import com.telxira.smsportal.meta.core.model.PhoneNumberStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.util.UUID;

@Builder
public record MetaPhoneNumberDto(

        @Schema(description = "Tenant ID", example = "00000000-0000-0000-0000-000000000000")
        UUID tenantId,
        @Schema(description = "Business account ID for WhatsApp", example = "00000000000000")
        String businessAccountId,
        @Schema(description = "Phone number external Id", example = "00000000-0000-0000-0000-000000000000")
        UUID externalId,
        @Schema(description = "Phone number id from WhatsApp", example = "00000000-0000-0000-0000-000000000000")
        String phoneNumberId,
        @Schema(description = "Phone number", example = "+48510510510")
        String phoneNumber,
        @Schema(description = "Custom name of the phone number", example = "Dev phone number 1")
        String name,
        @Schema(description = "Phone number status from Meta", example = "Connected")
        PhoneNumberStatus status,
        @Schema(description = "Phone number status from our DB", example = "false")
        boolean isActive

) {
}
