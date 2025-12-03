package com.telxira.smsportal.meta.expose.typed.template.component.register.button;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplateOtpButton extends WhatsAppRegisterTemplateButton {

    private String otp_type;
    private String text;

    public WhatsAppRegisterTemplateOtpButton() {
        super(WhatsAppRegisterTemplateButtonType.OTP);

    }
}
