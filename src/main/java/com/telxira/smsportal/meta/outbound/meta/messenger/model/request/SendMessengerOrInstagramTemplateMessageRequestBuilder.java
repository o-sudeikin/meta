package com.telxira.smsportal.meta.outbound.meta.messenger.model.request;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTemplateMessage;
import com.telxira.smsportal.meta.core.require.SendMessengerOrInstagramMessageRequestBuilder;
import com.telxira.smsportal.meta.expose.typed.template.messenger.payload.MessengerTemplateMessageDataPayload;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageRequest;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.SendMessengerAndInstagramTemplateMessageRequest;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import static com.telxira.smsportal.meta.core.model.message.MessageType.TEMPLATE_MESSENGER;

@RequiredArgsConstructor
public class SendMessengerOrInstagramTemplateMessageRequestBuilder implements SendMessengerOrInstagramMessageRequestBuilder {

    private final ObjectMapper objectMapper;

    @Override
    @SneakyThrows
    public MessengerMessageRequest buildRequest(MetaMessage message) {
        MetaTemplateMessage templateMessage = (MetaTemplateMessage) message;
        MetaPhoneNumber phoneNumber = message.phoneNumber();
        MessengerTemplateMessageDataPayload payload = objectMapper.readValue(templateMessage.jsonContent(), MessengerTemplateMessageDataPayload.class);
        return MessengerMessageRequest.builder()
                .accessToken(phoneNumber.account().accessToken())
                .senderId(phoneNumber.source())
                .message(SendMessengerAndInstagramTemplateMessageRequest.builder()
                        .recipientId(message.destination())
                        .type(TEMPLATE_MESSENGER.encode())
                        .payload(payload)
                        .build()
                )
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaTemplateMessage;
    }
}
