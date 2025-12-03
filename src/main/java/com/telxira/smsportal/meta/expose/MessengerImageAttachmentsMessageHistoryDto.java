package com.telxira.smsportal.meta.expose;

import lombok.Builder;

import java.util.List;

@Builder
public record MessengerImageAttachmentsMessageHistoryDto(
        List<MessengerImageHistoryDto> images
) implements MetaMessageHistoryDto.MessageHistoryContentDto {
    // empty by design
}
