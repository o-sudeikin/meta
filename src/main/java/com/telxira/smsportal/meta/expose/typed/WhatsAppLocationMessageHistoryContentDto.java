package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import lombok.Builder;

@Builder
public record WhatsAppLocationMessageHistoryContentDto(
        String name,
        String address,
        String latitude,
        String longitude
) implements MessageHistoryContentDto {
    // empty by design
}
