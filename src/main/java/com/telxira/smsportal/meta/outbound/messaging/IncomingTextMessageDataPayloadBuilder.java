package com.telxira.smsportal.meta.outbound.messaging;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.typed.TextMessageDataPayload;

public class IncomingTextMessageDataPayloadBuilder implements IncomingMessageDataPayloadBuilder {

    @Override
    public IncomingMessageData.Payload buildFrom(MetaMessage message) {
        MetaTextMessage textMessage = (MetaTextMessage) message;
        return TextMessageDataPayload.builder()
                .text(textMessage.text())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaTextMessage && MessageType.TEXT.equals(message.messageType()) ;
    }
}
