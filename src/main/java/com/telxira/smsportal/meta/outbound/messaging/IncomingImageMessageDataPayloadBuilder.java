package com.telxira.smsportal.meta.outbound.messaging;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.typed.ImageMessageDataPayload;
import com.telxira.smsportal.meta.expose.typed.MediaAttachmentData;

public class IncomingImageMessageDataPayloadBuilder implements IncomingMessageDataPayloadBuilder {

    @Override
    public IncomingMessageData.Payload buildFrom(MetaMessage message) {
        MetaImageMessage imageMessage = (MetaImageMessage) message;
        return ImageMessageDataPayload.builder()
                .link(imageMessage.link())
                .caption(imageMessage.caption())
                .media(MediaAttachmentData.from(imageMessage.attachments()))
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaImageMessage;
    }
}
