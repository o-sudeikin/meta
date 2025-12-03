package com.telxira.smsportal.meta.outbound.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaInteractiveMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.typed.IncomingInteractiveMessageDataPayload;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

@RequiredArgsConstructor
public class IncomingInteractiveMessageDataPayloadBuilder implements IncomingMessageDataPayloadBuilder {

    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public IncomingMessageData.Payload buildFrom(MetaMessage message) {
        MetaInteractiveMessage interactive = (MetaInteractiveMessage) message;
        return new IncomingInteractiveMessageDataPayload(
                objectMapper.readValue(interactive.jsonContent(), IncomingInteractiveMessageDataPayload.Interactive.class)
        );
    }


    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaInteractiveMessage;
    }


}
