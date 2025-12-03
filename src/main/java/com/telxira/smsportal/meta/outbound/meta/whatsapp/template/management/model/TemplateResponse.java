package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterTemplateComponent;
import lombok.Builder;

import java.util.List;


@Builder
public record TemplateResponse(

        String id,
        String name,
        WhatsAppTemplateLanguageType language,
        TemplateCategory category,
        String status,
        List<WhatsAppRegisterTemplateComponent> components
) {
    //empty by design
}
