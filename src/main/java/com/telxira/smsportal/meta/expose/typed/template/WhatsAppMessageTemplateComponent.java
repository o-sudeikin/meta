package com.telxira.smsportal.meta.expose.typed.template;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.telxira.smsportal.meta.expose.typed.template.component.message.WhatsAppMessageTemplateBodyComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.message.WhatsAppMessageTemplateButtonComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.message.WhatsAppMessageTemplateHeaderComponent;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type")
@JsonSubTypes({@JsonSubTypes.Type(value = WhatsAppMessageTemplateButtonComponent.class, name = "button"),
        @JsonSubTypes.Type(value = WhatsAppMessageTemplateHeaderComponent.class, name = "header"),
        @JsonSubTypes.Type(value = WhatsAppMessageTemplateBodyComponent.class, name = "body")})
@Data
@NoArgsConstructor
public abstract class WhatsAppMessageTemplateComponent {

    private WhatsAppMessageComponentType type;
    private List<WhatsAppTemplateParameter> parameters;

    public WhatsAppMessageTemplateComponent(WhatsAppMessageComponentType type, List<WhatsAppTemplateParameter> parameters) {
        this.type = type;
        this.parameters = parameters;
    }

}
