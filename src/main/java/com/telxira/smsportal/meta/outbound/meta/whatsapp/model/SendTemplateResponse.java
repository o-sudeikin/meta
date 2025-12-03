package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterTemplateComponent;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.TemplateCategory;
import lombok.Builder;

import java.util.List;


@Builder
public record SendTemplateResponse(
        List<WhatsAppRegisterTemplateComponent> components,
        String name,
        String language,
        String id,
        TemplateCategory category,
        TemplateCategory previousCategory,
        String status
) {
    // empty by design
}
