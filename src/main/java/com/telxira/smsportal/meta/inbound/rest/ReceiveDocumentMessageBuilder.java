package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaDocumentMessage;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message.Document;

import static com.telxira.smsportal.meta.core.model.message.MessageType.DOCUMENT;

public class ReceiveDocumentMessageBuilder implements ReceiveMessageBuilder {

    @Override
    public MetaMessage buildMessage(Message message) {
        Document document = message.document();
        return MetaDocumentMessage.builder()
                .mediaId(document.id())
                .mimeType(document.mimeType())
                .caption(document.caption())
                .filename(document.filename())
                .build();
    }

    @Override
    public MessageType getMessageType() {
        return DOCUMENT;
    }
}
