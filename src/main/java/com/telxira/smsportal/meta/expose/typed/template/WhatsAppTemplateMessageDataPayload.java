package com.telxira.smsportal.meta.expose.typed.template;

import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.TypedMessagePayload;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

import static com.telxira.smsportal.meta.core.model.message.MessageType.TEMPLATE_WHATSAPP;

@ToString(callSuper = true)
@Getter
@NoArgsConstructor
public class WhatsAppTemplateMessageDataPayload extends TypedMessagePayload implements OutgoingMessageData.Payload {

    private List<WhatsAppMessageTemplateComponent> components;
    private String name;
    private String languageCode;

    @Builder
    public WhatsAppTemplateMessageDataPayload(
            List<WhatsAppMessageTemplateComponent> components, String name, String languageCode
    ) {
        super(TEMPLATE_WHATSAPP);
        this.components = components;
        this.name = name;
        this.languageCode = languageCode;
    }
}
