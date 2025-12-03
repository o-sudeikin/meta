package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateStatusData;

public record RegisterWhatsAppTemplateStatusEvent(
        WhatsAppTemplateStatusData status
) {
    // empty by design
}
