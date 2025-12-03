package com.telxira.smsportal.meta.expose.typed.template.component.register.button;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class WhatsAppRegisterTemplateUrlButton extends WhatsAppRegisterTemplateButton {

    private String url;

    private String text;

    private List<String> urlExample;

    public WhatsAppRegisterTemplateUrlButton() {
        super(WhatsAppRegisterTemplateButtonType.URL);
    }
}
