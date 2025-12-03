package com.telxira.smsportal.meta.expose.typed.template.parameter;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppParameterType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateParameter;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class WhatsAppTemplateImageParameter extends WhatsAppTemplateParameter implements WhatsAppTemplateLinkParameter {

    private WhatsAppTemplateMediaParameterData image;

    public WhatsAppTemplateImageParameter() {
        super(WhatsAppParameterType.IMAGE);
    }

    @Override
    public String getLink() {
        return image.getLink();
    }

    @Override
    public void setLink(String link) {
        image.setLink(link);
    }
}
