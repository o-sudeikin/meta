package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.core.model.WhatsAppTemplate;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTemplateMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageHistoryContentBuilder;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import com.telxira.smsportal.meta.expose.typed.MetaTemplateMessageHistoryContentDto;

public class MetaTemplateMessageHistoryContentBuilder implements MetaMessageHistoryContentBuilder {

    @Override
    public MessageHistoryContentDto buildContent(MetaMessage message) {
        MetaTemplateMessage templateMessage = (MetaTemplateMessage) message;
        WhatsAppTemplate template = templateMessage.template();
        return MetaTemplateMessageHistoryContentDto.builder()
                .businessAccountId(template.businessAccountId())
                .templateName(template.name())
                .languageType(template.languageType().encode())
                .build();
    }

    @Override
    public boolean accept(MetaMessage message) {
        return message instanceof MetaTemplateMessage;
    }
}
