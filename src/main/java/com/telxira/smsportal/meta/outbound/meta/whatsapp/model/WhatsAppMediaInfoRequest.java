package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record WhatsAppMediaInfoRequest(
        String accessToken,
        String fromPhoneNumberId,
        String mediaId
) implements AuthorizedRequest {
    // empty by design
}
