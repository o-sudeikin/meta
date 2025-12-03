package com.telxira.smsportal.meta.expose.typed.template.component.register;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterTemplateComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.register.example.WhatsAppRegisterHeaderTemplateComponentExample;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data

public class WhatsAppRegisterTemplateHeaderComponent extends WhatsAppRegisterTemplateComponent {
    private WhatsAppHeaderTemplateFormat format;
    private WhatsAppRegisterHeaderTemplateComponentExample example;

    public WhatsAppRegisterTemplateHeaderComponent() {
        super(WhatsAppRegisterComponentType.HEADER, null);
    }
}
