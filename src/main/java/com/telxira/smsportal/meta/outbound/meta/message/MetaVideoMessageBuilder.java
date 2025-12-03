package com.telxira.smsportal.meta.outbound.meta.message;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaVideoMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.MediaMessageDataPayload;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MetaVideoMessageBuilder extends MetaMediaMessageBuilder implements MetaMessageBuilder {

    public MetaVideoMessageBuilder(ExternalMediaMessageLinkBuilder linkBuilder) {
        super(linkBuilder);
    }

    @Override
    public MetaMessage buildMessage(OutgoingMessageData data) {
        MediaMessageDataPayload video = (MediaMessageDataPayload) data.getMessage();
        UUID externalId = data.getMessageId();
        return MetaVideoMessage.builder()
                .externalId(externalId)
                .mediaId(video.getId())
                .originUrl(video.getLink())
                .link(linkBuilder.buildExternalLink(externalId))
                .caption(video.getCaption())
                .build();
    }

    @Override
    public boolean accept(OutgoingMessageData data) {
        return MessageType.VIDEO.equals(data.getMessage().getType());
    }
}
