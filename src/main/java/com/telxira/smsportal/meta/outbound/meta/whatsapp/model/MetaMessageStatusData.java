package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.expose.StatusInfo;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.meta.model.MessageStatusData;
import lombok.Builder;

import java.time.Instant;

@Builder
public record MetaMessageStatusData(
        String metaMessageId,
        StatusType status,
        String details,
        Instant timestamp,
        Conversation conversation
) implements MessageStatusData {

    public StatusInfo info() {
        return StatusInfo.builder()
                .status(status)
                .details(details)
                .timestamp(timestamp)
                .build();
    }

    @Builder
    public record Conversation(
            String id,
            Instant expirationTimestamp,
            ConversationCategory category
    ) {
        // empty by design
    }
}
