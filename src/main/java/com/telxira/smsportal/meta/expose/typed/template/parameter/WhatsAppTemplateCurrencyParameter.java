    package com.telxira.smsportal.meta.expose.typed.template.parameter;

    import com.telxira.smsportal.meta.expose.typed.template.WhatsAppParameterType;
    import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateParameter;
    import lombok.EqualsAndHashCode;
    import lombok.Getter;

    @EqualsAndHashCode(callSuper = true)
    @Getter
    public class WhatsAppTemplateCurrencyParameter extends WhatsAppTemplateParameter{

        private WhatsAppTemplateCurrencyParameterData currency;

        public WhatsAppTemplateCurrencyParameter() {
            super(WhatsAppParameterType.CURRENCY);
        }
    }
