package com.telxira.smsportal.meta.expose.typed.template;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.telxira.smsportal.meta.expose.typed.template.component.register.WhatsAppRegisterTemplateBodyComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.register.WhatsAppRegisterTemplateButtonComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.register.WhatsAppRegisterTemplateFooterComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.register.WhatsAppRegisterTemplateHeaderComponent;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type")
@JsonSubTypes({@JsonSubTypes.Type(value = WhatsAppRegisterTemplateButtonComponent.class, name = "BUTTONS"),
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplateFooterComponent.class, name = "FOOTER"),
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplateHeaderComponent.class, name = "HEADER"),
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplateBodyComponent.class, name = "BODY")})
@Data
@NoArgsConstructor
@Valid
public abstract class WhatsAppRegisterTemplateComponent{

    private WhatsAppRegisterComponentType type;
    private String text;

    public WhatsAppRegisterTemplateComponent(WhatsAppRegisterComponentType type, String text) {
        this.type = type;
        this.text = text;
    }
}
