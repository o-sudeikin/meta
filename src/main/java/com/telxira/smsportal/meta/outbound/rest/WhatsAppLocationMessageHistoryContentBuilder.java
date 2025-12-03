package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaLocationMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import com.telxira.smsportal.meta.expose.typed.WhatsAppLocationMessageHistoryContentDto;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;

public class WhatsAppLocationMessageHistoryContentBuilder implements MetaMessageHistoryContentBuilder {

    @Override
    public MessageHistoryContentDto buildContent(MetaMessage message) {
        MetaLocationMessage location = (MetaLocationMessage) message;
        return WhatsAppLocationMessageHistoryContentDto.builder()
                .name(location.name())
                .address(location.address())
                .latitude(location.latitude())
                .longitude(location.longitude())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message.channel() == WHATSAPP
                && message instanceof MetaLocationMessage;
    }
}
