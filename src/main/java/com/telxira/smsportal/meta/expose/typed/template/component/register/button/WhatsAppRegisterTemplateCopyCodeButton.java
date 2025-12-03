package com.telxira.smsportal.meta.expose.typed.template.component.register.button;


import com.telxira.smsportal.meta.util.validation.AlphanumericList;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplateCopyCodeButton extends WhatsAppRegisterTemplateButton {

    @AlphanumericList(message = "Each example element must contain only letters and numbers")
    private List<String> example;

    public WhatsAppRegisterTemplateCopyCodeButton() {
        super(WhatsAppRegisterTemplateButtonType.COPY_CODE);
    }
}
