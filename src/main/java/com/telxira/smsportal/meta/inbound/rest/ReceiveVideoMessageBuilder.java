package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaVideoMessage;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message;

import static com.telxira.smsportal.meta.core.model.message.MessageType.VIDEO;

public class ReceiveVideoMessageBuilder implements ReceiveMessageBuilder {

    @Override
    public MetaMessage buildMessage(Message message) {
        Message.Video video = message.video();
        return MetaVideoMessage.builder()
                .mediaId(video.id())
                .mimeType(video.mimeType())
                .caption(video.caption())
                .build();
    }

    @Override
    public MessageType getMessageType() {
        return VIDEO;
    }
}
