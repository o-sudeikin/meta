package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaDocumentMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import com.telxira.smsportal.meta.expose.typed.MetaDocumentMessageHistoryContentDto;

public class MetaDocumentMessageHistoryContentBuilder implements MetaMessageHistoryContentBuilder {

    @Override
    public MessageHistoryContentDto buildContent(MetaMessage message) {
        MetaDocumentMessage document = (MetaDocumentMessage) message;
        return MetaDocumentMessageHistoryContentDto.builder()
                .mediaId(document.mediaId())
                .mediaUrl(document.link())
                .filename(document.filename())
                .caption(document.caption())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaDocumentMessage;
    }
}
