package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import lombok.Builder;

@Builder
public record WhatsAppTemplateStatusData(
        String businessAccountId,
        String event,
        String messageTemplateName,
        WhatsAppReason reason
) {
    // empty by design
}
