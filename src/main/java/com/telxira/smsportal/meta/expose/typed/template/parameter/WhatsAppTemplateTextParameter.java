package com.telxira.smsportal.meta.expose.typed.template.parameter;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppParameterType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateParameter;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@EqualsAndHashCode(callSuper = true)
@Getter
public class WhatsAppTemplateTextParameter extends WhatsAppTemplateParameter{

    private String text;

    public WhatsAppTemplateTextParameter() {
        super(WhatsAppParameterType.TEXT);
    }
}
