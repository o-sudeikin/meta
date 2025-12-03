package com.telxira.smsportal.meta.inbound.rest;


import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaButtonMessage;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

import static com.telxira.smsportal.meta.core.model.message.MessageType.BUTTON;

@RequiredArgsConstructor
public class ReceiveButtonMessageBuilder implements ReceiveMessageBuilder {

    @SneakyThrows
    @Override
    public MetaMessage buildMessage(WhatsAppWebhookPayload.Entry.Change.Value.Message message) {
        WhatsAppWebhookPayload.Entry.Change.Value.Button button = message.button();
        return MetaButtonMessage.builder()
                .metaMessageContextId(message.context().id())
                .text(button.text())
                .payload(button.payload())
                .build();
    }

    @Override
    public MessageType getMessageType() {
        return BUTTON;
    }
}
