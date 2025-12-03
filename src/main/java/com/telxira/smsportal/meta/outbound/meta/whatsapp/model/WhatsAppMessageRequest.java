package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record WhatsAppMessageRequest(
        String accessToken,
        String fromPhoneNumberId,
        MessageRequest message
) implements AuthorizedRequest {
    // empty by design
}
