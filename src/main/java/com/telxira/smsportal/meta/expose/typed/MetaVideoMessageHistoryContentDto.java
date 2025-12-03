package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import lombok.Builder;

@Builder
public record MetaVideoMessageHistoryContentDto(
        String mediaId,
        String mediaUrl,
        String caption
) implements MessageHistoryContentDto {
    // empty by design
}
