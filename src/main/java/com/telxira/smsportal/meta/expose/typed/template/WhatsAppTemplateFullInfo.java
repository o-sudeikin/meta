package com.telxira.smsportal.meta.expose.typed.template;

import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.TemplateCategory;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateLanguageType;

import java.util.List;

public record WhatsAppTemplateFullInfo(Long id,
                                       String status,
                                       String name,
                                       WhatsAppTemplateLanguageType languageType,
                                       TemplateCategory category,
                                       List<WhatsAppRegisterTemplateComponent> components) {
}
