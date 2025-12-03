package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaLocationMessage;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload.Entry.Change.Value.Message.Location;

import static com.telxira.smsportal.meta.core.model.message.MessageType.LOCATION;

public class ReceiveLocationMessageBuilder implements ReceiveMessageBuilder {

    @Override
    public MetaMessage buildMessage(Message message) {
        Location location = message.location();
        return MetaLocationMessage.builder()
                .name(location.name())
                .address(location.address())
                .latitude(location.latitude())
                .longitude(location.longitude())
                .build();
    }

    @Override
    public MessageType getMessageType() {
        return LOCATION;
    }
}
