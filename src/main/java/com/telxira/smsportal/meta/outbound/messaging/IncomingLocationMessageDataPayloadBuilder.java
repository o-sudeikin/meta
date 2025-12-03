package com.telxira.smsportal.meta.outbound.messaging;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaLocationMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.expose.typed.LocationMessageDataPayload;

public class IncomingLocationMessageDataPayloadBuilder implements IncomingMessageDataPayloadBuilder {

    @Override
    public IncomingMessageData.Payload buildFrom(MetaMessage message) {
        MetaLocationMessage location = (MetaLocationMessage) message;
        return LocationMessageDataPayload.builder()
                .name(location.name())
                .address(location.address())
                .latitude(location.latitude())
                .longitude(location.longitude())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaLocationMessage;
    }
}
