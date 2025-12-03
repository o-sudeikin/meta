package com.telxira.smsportal.meta.inbound.rest;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaInteractiveMessage;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Interactive;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import static com.telxira.smsportal.meta.core.model.message.MessageType.INTERACTIVE;

@RequiredArgsConstructor
public class ReceiveInteractiveMessageBuilder implements ReceiveMessageBuilder {

    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public MetaMessage buildMessage(Message message) {
        Interactive interactive = message.interactive();
        return MetaInteractiveMessage.builder()
                .jsonContent(objectMapper.writeValueAsString(interactive))
                .build();
    }

    @Override
    public MessageType getMessageType() {
        return INTERACTIVE;
    }
}
