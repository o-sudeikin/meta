package com.telxira.smsportal.meta.outbound.meta.message;

import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaLocationMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.LocationMessageDataPayload;
import org.springframework.stereotype.Service;

@Service
public class MetaLocationMessageBuilder implements MetaMessageBuilder {

    @Override
    public MetaMessage buildMessage(OutgoingMessageData data) {
        LocationMessageDataPayload location = (LocationMessageDataPayload) data.getMessage();
        return MetaLocationMessage.builder()
                .externalId(data.getMessageId())
                .longitude(location.getLongitude())
                .latitude(location.getLatitude())
                .name(location.getName())
                .address(location.getAddress())
                .build();
    }

    @Override
    public boolean accept(OutgoingMessageData data) {
        return MessageType.LOCATION.equals(data.getMessage().getType());
    }
}
