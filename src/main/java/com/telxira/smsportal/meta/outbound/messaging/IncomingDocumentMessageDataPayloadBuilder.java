package com.telxira.smsportal.meta.outbound.messaging;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaDocumentMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.typed.DocumentMessageDataPayload;

public class IncomingDocumentMessageDataPayloadBuilder implements IncomingMessageDataPayloadBuilder {

    @Override
    public IncomingMessageData.Payload buildFrom(MetaMessage message) {
        MetaDocumentMessage documentMessage = (MetaDocumentMessage) message;
        return DocumentMessageDataPayload.builder()
                .link(documentMessage.link())
                .caption(documentMessage.caption())
                .filename(documentMessage.filename())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaDocumentMessage;
    }
}
