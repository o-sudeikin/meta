package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record WhatsAppTemplateUpdateRequest(
        String accessToken,
        String whatsAppMessageTemplateId,
        String name,
        MessageTemplateUpdateRequest updateRequest
) implements AuthorizedRequest {
    // empty by design
}
