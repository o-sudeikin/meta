package com.telxira.smsportal.meta.outbound.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaButtonMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.typed.IncomingButtonMessageDataPayload;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

@RequiredArgsConstructor
public class IncomingButtonMessageDataPayloadBuilder implements IncomingMessageDataPayloadBuilder {

    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Override
    public IncomingMessageData.Payload buildFrom(MetaMessage message) {
        MetaButtonMessage buttonMessage = (MetaButtonMessage) message;
        return new IncomingButtonMessageDataPayload( new IncomingButtonMessageDataPayload.Button(buttonMessage.payload(), buttonMessage.text()));
    }


    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaButtonMessage;
    }


}
