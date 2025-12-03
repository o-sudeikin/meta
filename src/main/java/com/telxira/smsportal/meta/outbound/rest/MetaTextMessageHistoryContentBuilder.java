package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import com.telxira.smsportal.meta.expose.typed.MetaTextMessageHistoryContentDto;

public class MetaTextMessageHistoryContentBuilder implements MetaMessageHistoryContentBuilder {

    @Override
    public MessageHistoryContentDto buildContent(MetaMessage message) {
        return MetaTextMessageHistoryContentDto.builder()
                .text(((MetaTextMessage) message).text())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaTextMessage;
    }
}
