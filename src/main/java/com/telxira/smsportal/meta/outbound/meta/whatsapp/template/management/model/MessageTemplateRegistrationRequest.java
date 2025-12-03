package com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterTemplateComponent;
import jakarta.validation.Valid;
import lombok.Builder;

import java.util.List;

@Builder
public record MessageTemplateRegistrationRequest(String name, WhatsAppTemplateLanguageType language,
                                                 TemplateCategory category,
                                                 @JsonProperty("allow_category_change") boolean allowCategoryChange,
                                                 @Valid List<WhatsAppRegisterTemplateComponent> components) {
    //empty by design
}
