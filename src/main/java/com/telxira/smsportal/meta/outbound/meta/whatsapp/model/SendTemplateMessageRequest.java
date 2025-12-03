package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.expose.typed.template.WhatsAppMessageTemplateComponent;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

import static com.telxira.smsportal.meta.core.model.message.MessageType.TEMPLATE_WHATSAPP;

@Getter
public class SendTemplateMessageRequest extends SendMessageRequest {

    private final Template template;

    @Builder
    public SendTemplateMessageRequest(String to, String templateName, String languageCode, List<WhatsAppMessageTemplateComponent> components) {
        super(to, TEMPLATE_WHATSAPP);
        this.template = new Template(templateName, new Language(languageCode), components);
    }

    public record Template(String name, Language language, List<WhatsAppMessageTemplateComponent> components) {
        //empty by design
    }

    private record Language(String code) {
        //empty by design
    }
}
