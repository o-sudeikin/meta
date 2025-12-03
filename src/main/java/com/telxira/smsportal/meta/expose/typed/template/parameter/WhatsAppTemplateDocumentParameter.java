package com.telxira.smsportal.meta.expose.typed.template.parameter;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppParameterType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateParameter;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class WhatsAppTemplateDocumentParameter extends WhatsAppTemplateParameter implements WhatsAppTemplateLinkParameter {

    private WhatsAppTemplateDocumentParameterData document;

    public WhatsAppTemplateDocumentParameter() {
        super(WhatsAppParameterType.DOCUMENT);
    }

    @Override
    public String getLink() {
        return document.getLink();
    }

    @Override
    public void setLink(String link) {
       document.setLink(link);
    }
}
