    package com.telxira.smsportal.meta.expose.typed.template.parameter;

    import com.telxira.smsportal.meta.expose.typed.template.WhatsAppParameterType;
    import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateParameter;
    import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
public class WhatsAppTemplateDateTimeParameter extends WhatsAppTemplateParameter{

    private WhatsAppTemplateDateTimeParameterData dateTime;
    public WhatsAppTemplateDateTimeParameter() {
        super(WhatsAppParameterType.DATE_TIME);
    }
}
