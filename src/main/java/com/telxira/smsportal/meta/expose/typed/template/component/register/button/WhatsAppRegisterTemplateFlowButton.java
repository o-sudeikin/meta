package com.telxira.smsportal.meta.expose.typed.template.component.register.button;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplateFlowButton extends WhatsAppRegisterTemplateButton {

    private String flow_type;
    private String text;

    public WhatsAppRegisterTemplateFlowButton() {
        super(WhatsAppRegisterTemplateButtonType.FLOW);

    }
}
