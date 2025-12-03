package com.telxira.smsportal.meta.outbound.meta.whatsapp.model.request;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaInteractiveMessage;
import com.telxira.smsportal.meta.core.require.SendWhatsAppMessageRequestBuilder;
import com.telxira.smsportal.meta.expose.typed.OutgoingInteractiveMessageDataPayload;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.WhatsAppMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.SendInteractiveMessageRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class SendInteractiveMessageRequestBuilder implements SendWhatsAppMessageRequestBuilder {

    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public WhatsAppMessageRequest buildRequest(MetaMessage message) {
        MetaInteractiveMessage interactive = (MetaInteractiveMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        OutgoingInteractiveMessageDataPayload.Interactive payloadInteractive = objectMapper.readValue(
                interactive.jsonContent(), OutgoingInteractiveMessageDataPayload.Interactive.class
        );
        return WhatsAppMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .fromPhoneNumberId(phoneNumber.source())
                .message(SendInteractiveMessageRequest.builder()
                        .to(message.destination())
                        .type(payloadInteractive.type())
                        .action(payloadInteractive.action())
                        .header(payloadInteractive.header())
                        .body(payloadInteractive.body())
                        .footer(payloadInteractive.footer())
                        .build())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaInteractiveMessage;
    }
}
