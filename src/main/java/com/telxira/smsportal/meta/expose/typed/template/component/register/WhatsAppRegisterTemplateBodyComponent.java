package com.telxira.smsportal.meta.expose.typed.template.component.register;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterTemplateComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.register.example.WhatsAppRegisterBodyTemplateComponentExample;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplateBodyComponent extends WhatsAppRegisterTemplateComponent {

    private WhatsAppRegisterBodyTemplateComponentExample example;
    private Boolean add_security_recommendation;

    public WhatsAppRegisterTemplateBodyComponent() {
        super(WhatsAppRegisterComponentType.BODY, null);
    }
}
