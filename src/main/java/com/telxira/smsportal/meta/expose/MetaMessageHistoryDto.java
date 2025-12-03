package com.telxira.smsportal.meta.expose;

import com.telxira.smsportal.meta.core.model.MessageDirection;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.expose.typed.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record MetaMessageHistoryDto(
        @Schema(description = "Message last update time", example = "2023-12-18T13:06:17.411563400Z")
        UUID id,
        String metaMessageId,
        @Schema(description = "Direction", example = "incoming", allowableValues = {"outgoing", "incoming"})
        MessageDirection direction,
        MessageType type,
        MessageHistoryContentDto message,
        @Schema(description = "StatusType", example = "incoming", allowableValues = {"rejected", "prepared", "NEW"})
        StatusType status,
        @Schema(description = "Message created time", example = "2023-12-18T13:06:17.411563400Z")
        Instant createdAt,
        @Schema(description = "Message created time in timestamp", example = "1759137906000")
        Long createdAtTimestamp,
        @Schema(description = "Message last update time", example = "2023-12-18T13:06:17.411563400Z")
        Instant updatedAt,
        @Schema(description = "Message last update time in timestamp", example = "1759137906000")
        Long updatedAtTimestamp,
        @Schema(description = "Status details", example = "Invalid message")
        String statusDetails,

        String phoneNumber

) {
    @Schema(oneOf = {
            MessengerImageAttachmentsMessageHistoryDto.class,
            MetaDocumentMessageHistoryContentDto.class,
            MetaImageMessageHistoryContentDto.class,
            MetaTemplateMessageHistoryContentDto.class,
            MetaTextMessageHistoryContentDto.class,
            MetaVideoMessageHistoryContentDto.class,
            WhatsAppInteractiveIncomingMessageHistoryContentDto.class,
            WhatsAppInteractiveOutgoingMessageHistoryContentDto.class,
            WhatsAppLocationMessageHistoryContentDto.class
    })
    public interface MessageHistoryContentDto {
        // empty by design
    }
}
