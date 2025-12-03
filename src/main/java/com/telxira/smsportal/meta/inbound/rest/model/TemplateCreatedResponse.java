package com.telxira.smsportal.meta.inbound.rest.model;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.TemplateCategory;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateLanguageType;

import java.util.UUID;

public record TemplateCreatedResponse(
        UUID externalId,
        String name,
        String whatsappMessageTemplateId,
        WhatsAppTemplateLanguageType languageType,
        TemplateCategory category,
        String status) {
}
