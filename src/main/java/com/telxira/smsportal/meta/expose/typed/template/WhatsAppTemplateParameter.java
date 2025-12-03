package com.telxira.smsportal.meta.expose.typed.template;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.telxira.smsportal.meta.expose.typed.template.parameter.*;
import lombok.Data;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type")
@JsonSubTypes({@JsonSubTypes.Type(value = WhatsAppTemplateTextParameter.class, name = "text"),
        @JsonSubTypes.Type(value = WhatsAppTemplateCurrencyParameter.class, name = "currency"),
        @JsonSubTypes.Type(value = WhatsAppTemplateDateTimeParameter.class, name = "date_time"),
        @JsonSubTypes.Type(value = WhatsAppTemplateImageParameter.class, name = "image"),
        @JsonSubTypes.Type(value = WhatsAppTemplateVideoParameter.class, name = "video"),
        @JsonSubTypes.Type(value = WhatsAppTemplateDocumentParameter.class, name = "document"),
        @JsonSubTypes.Type(value = WhatsAppTemplateButtonPayloadParameter.class, name = "payload"),
        @JsonSubTypes.Type(value = WhatsAppTemplateButtonCouponCodeParameter.class, name = "coupon_code")
})
@Data
public abstract class WhatsAppTemplateParameter {

    private WhatsAppParameterType type;

    @JsonCreator
    public WhatsAppTemplateParameter(WhatsAppParameterType type) {
        this.type = type;
    }
}
