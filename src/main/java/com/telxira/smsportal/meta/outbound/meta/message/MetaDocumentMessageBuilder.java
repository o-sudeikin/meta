package com.telxira.smsportal.meta.outbound.meta.message;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaDocumentMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.DocumentMessageDataPayload;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MetaDocumentMessageBuilder extends MetaMediaMessageBuilder implements MetaMessageBuilder {

    public MetaDocumentMessageBuilder(ExternalMediaMessageLinkBuilder linkBuilder) {
        super(linkBuilder);
    }

    @Override
    public MetaMessage buildMessage(OutgoingMessageData data) {
        DocumentMessageDataPayload document = (DocumentMessageDataPayload) data.getMessage();
        UUID externalId = data.getMessageId();
        return MetaDocumentMessage.builder()
                .externalId(externalId)
                .mediaId(document.getId())
                .originUrl(document.getLink())
                .link(linkBuilder.buildExternalLink(externalId))
                .caption(document.getCaption())
                .filename(document.getFilename())
                .build();
    }

    @Override
    public boolean accept(OutgoingMessageData data) {
        return MessageType.DOCUMENT.equals(data.getMessage().getType());
    }
}
