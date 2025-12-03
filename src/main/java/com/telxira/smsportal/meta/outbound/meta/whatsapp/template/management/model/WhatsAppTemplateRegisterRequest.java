package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record WhatsAppTemplateRegisterRequest(
        String accessToken,
        String whatsAppBusinessAccountId,
        MessageTemplateRegistrationRequest templateRequest
) implements AuthorizedRequest {
    // empty by design
}
