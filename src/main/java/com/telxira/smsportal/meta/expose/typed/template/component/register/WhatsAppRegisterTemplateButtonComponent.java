package com.telxira.smsportal.meta.expose.typed.template.component.register;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterComponentType;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppRegisterTemplateComponent;
import com.telxira.smsportal.meta.expose.typed.template.component.register.button.WhatsAppRegisterTemplateButton;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplateButtonComponent extends WhatsAppRegisterTemplateComponent {

    @Valid
    private List<WhatsAppRegisterTemplateButton> buttons;

    public WhatsAppRegisterTemplateButtonComponent() {
        super(WhatsAppRegisterComponentType.BUTTONS, null);
    }
}
