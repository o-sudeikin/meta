package com.telxira.smsportal.meta.expose.typed.template.component.register.button;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplatePhoneNumberButton extends WhatsAppRegisterTemplateButton {
    private String text;

    private String phoneNumber;

    public WhatsAppRegisterTemplatePhoneNumberButton() {
        super(WhatsAppRegisterTemplateButtonType.PHONE_NUMBER);
    }
}
