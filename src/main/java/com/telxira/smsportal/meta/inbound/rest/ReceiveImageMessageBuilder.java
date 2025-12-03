package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message.Image;

import static com.telxira.smsportal.meta.core.model.message.MessageType.IMAGE;

public class ReceiveImageMessageBuilder implements ReceiveMessageBuilder {

    @Override
    public MetaMessage buildMessage(Message message) {
        Image image = message.image();
        return MetaImageMessage.builder()
                .mediaId(image.id())
                .mimeType(image.mimeType())
                .caption(image.caption())
                .build();
    }

    @Override
    public MessageType getMessageType() {
        return IMAGE;
    }
}
