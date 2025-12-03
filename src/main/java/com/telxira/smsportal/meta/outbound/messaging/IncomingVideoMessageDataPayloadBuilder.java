package com.telxira.smsportal.meta.outbound.messaging;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaVideoMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.typed.VideoMessageDataPayload;

public class IncomingVideoMessageDataPayloadBuilder implements IncomingMessageDataPayloadBuilder {

    @Override
    public IncomingMessageData.Payload buildFrom(MetaMessage message) {
        MetaVideoMessage videoMessage = (MetaVideoMessage) message;
        return VideoMessageDataPayload.builder()
                .link(videoMessage.link())
                .caption(videoMessage.caption())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaVideoMessage;
    }
}
