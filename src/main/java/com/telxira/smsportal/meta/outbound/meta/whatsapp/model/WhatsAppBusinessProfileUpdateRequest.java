package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record WhatsAppBusinessProfileUpdateRequest(
        String accessToken,
        String fromPhoneNumberId,
        BusinessProfileRequest businessProfileRequest
) implements AuthorizedRequest {
    // empty by design
}
