package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import com.telxira.smsportal.meta.expose.typed.MetaImageMessageHistoryContentDto;

import static org.apache.commons.collections4.CollectionUtils.isEmpty;

public class MetaImageMessageHistoryContentBuilder implements MetaMessageHistoryContentBuilder {

    @Override
    public MessageHistoryContentDto buildContent(MetaMessage message) {
        MetaImageMessage image = (MetaImageMessage) message;
        return MetaImageMessageHistoryContentDto.builder()
                .mediaId(image.mediaId())
                .mediaUrl(image.link())
                .caption(image.caption())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaImageMessage
                && isEmpty(((MetaImageMessage) message).attachments());
    }
}
