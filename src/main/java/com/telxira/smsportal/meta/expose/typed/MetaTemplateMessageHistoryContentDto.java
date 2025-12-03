package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import lombok.Builder;

@Builder
public record MetaTemplateMessageHistoryContentDto(
        String templateName,
        String languageType,
        String businessAccountId
) implements MessageHistoryContentDto {
    // empty by design
}
