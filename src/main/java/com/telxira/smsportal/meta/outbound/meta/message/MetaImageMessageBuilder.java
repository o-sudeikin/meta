package com.telxira.smsportal.meta.outbound.meta.message;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.MediaMessageDataPayload;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MetaImageMessageBuilder extends MetaMediaMessageBuilder implements MetaMessageBuilder {

    public MetaImageMessageBuilder(ExternalMediaMessageLinkBuilder linkBuilder) {
        super(linkBuilder);
    }

    @Override
    public MetaMessage buildMessage(OutgoingMessageData data) {
        MediaMessageDataPayload image = (MediaMessageDataPayload) data.getMessage();
        UUID externalId = data.getMessageId();
        return MetaImageMessage.builder()
                .externalId(externalId)
                .mediaId(image.getId())
                .originUrl(image.getLink())
                .link(linkBuilder.buildExternalLink(externalId))
                .caption(image.getCaption())
                .build();
    }

    @Override
    public boolean accept(OutgoingMessageData data) {
        return MessageType.IMAGE.equals(data.getMessage().getType());
    }
}
