package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import com.telxira.smsportal.meta.outbound.meta.model.AuthorizedRequest;
import lombok.Builder;

@Builder
public record WhatsAppTemplateDeleteRequest(
        String accessToken,
        String whatsAppBusinessAccountId,
        String templateName,
        String templateId
) implements AuthorizedRequest {
    // empty by design
}
