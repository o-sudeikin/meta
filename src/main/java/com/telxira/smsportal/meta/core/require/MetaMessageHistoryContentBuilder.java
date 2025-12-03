package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;

public interface MetaMessageHistoryContentBuilder {

    MessageHistoryContentDto buildContent(MetaMessage message);

    boolean accept(MetaMessage message);
}
