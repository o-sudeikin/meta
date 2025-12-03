package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import lombok.Builder;

@Builder
public record MetaDocumentMessageHistoryContentDto(
        String mediaId,
        String mediaUrl,
        String filename,
        String caption
) implements MessageHistoryContentDto {
    // empty by design
}
