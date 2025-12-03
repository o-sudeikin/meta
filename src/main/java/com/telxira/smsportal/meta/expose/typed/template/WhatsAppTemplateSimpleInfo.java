package com.telxira.smsportal.meta.expose.typed.template;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateLanguageType;

public record WhatsAppTemplateSimpleInfo(String name, String status, String category,
                                         String whatsAppMessageTemplateId, WhatsAppTemplateLanguageType language) {
}
