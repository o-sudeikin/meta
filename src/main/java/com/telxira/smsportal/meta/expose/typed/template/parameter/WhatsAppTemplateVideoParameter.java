package com.telxira.smsportal.meta.expose.typed.template.parameter;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppParameterType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateParameter;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@EqualsAndHashCode(callSuper = true)
@Setter
@Getter
public class WhatsAppTemplateVideoParameter extends WhatsAppTemplateParameter implements WhatsAppTemplateLinkParameter {

    private WhatsAppTemplateMediaParameterData video;

    public WhatsAppTemplateVideoParameter() {
        super(WhatsAppParameterType.VIDEO);
    }

    @Override
    public String getLink() {
        return video.getLink();
    }

    @Override
    public void setLink(String link) {
        video.setLink(link);
    }
}
