package com.telxira.smsportal.meta.expose.typed.template.component.register.button;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplatePhoneNumberButton.class, name = "PHONE_NUMBER"),
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplateUrlButton.class, name = "URL"),
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplateQuickReplyButton.class, name = "QUICK_REPLY"),
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplateCopyCodeButton.class, name = "COPY_CODE"),
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplateOtpButton.class, name = "OTP"),
        @JsonSubTypes.Type(value = WhatsAppRegisterTemplateFlowButton.class, name = "FLOW")
})
@Data
public class WhatsAppRegisterTemplateButton {

    private String text;
    private WhatsAppRegisterTemplateButtonType type;

    public WhatsAppRegisterTemplateButton(WhatsAppRegisterTemplateButtonType type) {
        this.type = type;
    }
}
