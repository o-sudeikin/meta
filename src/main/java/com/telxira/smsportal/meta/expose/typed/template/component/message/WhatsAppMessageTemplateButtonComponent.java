package com.telxira.smsportal.meta.expose.typed.template.component.message;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppMessageButtonSubType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppMessageComponentType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppMessageTemplateComponent;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=true)
public class WhatsAppMessageTemplateButtonComponent extends WhatsAppMessageTemplateComponent{

    private Long index;
    private WhatsAppMessageButtonSubType subType;

    public WhatsAppMessageTemplateButtonComponent() {
        super(WhatsAppMessageComponentType.BUTTON, null);
    }
}
