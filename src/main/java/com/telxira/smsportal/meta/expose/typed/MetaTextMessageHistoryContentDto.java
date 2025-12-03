package com.telxira.smsportal.meta.expose.typed;

import com.telxira.smsportal.meta.expose.MetaMessageHistoryDto.MessageHistoryContentDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record MetaTextMessageHistoryContentDto(
        @Schema(description = "Message text", example = "example\nmessage text")
        String text
) implements MessageHistoryContentDto {
    // empty by design
}
