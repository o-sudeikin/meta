package com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTemplateMessage;
import com.telxira.smsportal.meta.core.require.SendWhatsAppMessageRequestBuilder;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppMessageTemplateComponent;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendTemplateMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SendTemplateMessageRequestBuilder implements SendWhatsAppMessageRequestBuilder {
    private final ObjectMapper objectMapper;

    @Override
    @SneakyThrows
    public WhatsAppMessageRequest buildRequest(MetaMessage message) {
        MetaTemplateMessage templateMessage = (MetaTemplateMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        WhatsAppTemplate template = templateMessage.template();
        List<WhatsAppMessageTemplateComponent> templateComponents = objectMapper.readValue(
                templateMessage.jsonContent(), new TypeReference<>() {
                }
        );
        return WhatsAppMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .fromPhoneNumberId(phoneNumber.source())
                .message(
                        SendTemplateMessageRequest.builder()
                                .to(message.destination())
                                .templateName(template.name())
                                .components(templateComponents)
                                .languageCode(template.languageType().name())
                                .build()
                )
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaTemplateMessage;
    }
}
