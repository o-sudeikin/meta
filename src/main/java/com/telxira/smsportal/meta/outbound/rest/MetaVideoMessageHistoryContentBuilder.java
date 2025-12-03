package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaVideoMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import com.telxira.smsportal.meta.expose.typed.MetaVideoMessageHistoryContentDto;

public class MetaVideoMessageHistoryContentBuilder implements MetaMessageHistoryContentBuilder {

    @Override
    public MessageHistoryContentDto buildContent(MetaMessage message) {
        MetaVideoMessage media = (MetaVideoMessage) message;
        return MetaVideoMessageHistoryContentDto.builder()
                .mediaId(media.mediaId())
                .mediaUrl(media.link())
                .caption(media.caption())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaVideoMessage;
    }
}
