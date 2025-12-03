package com.telxira.smsportal.meta.expose.typed.template.component.register.button;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplateQuickReplyButton extends WhatsAppRegisterTemplateButton {

    private String text;

    private List<String> example;

    public WhatsAppRegisterTemplateQuickReplyButton() {
        super(WhatsAppRegisterTemplateButtonType.QUICK_REPLY);

    }
}
