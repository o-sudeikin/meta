package com.telxira.smsportal.meta.expose;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_EMPTY;

public record OutgoingMessageStatusData(
        ChannelType channel,

        UUID tenantId,

        UUID accountId,

        @JsonProperty("clientMessageUniqueId")
        UUID messageId,

        @JsonProperty("messageStatus")
        StatusType status,

        @JsonInclude(NON_EMPTY)
        String details,

        String trackingData,

        Long statusTime,

        @JsonIgnore
        @NotNull
        String appId
) implements MessagingSystem.QueueMessage {
    @Builder
    public OutgoingMessageStatusData(
            ChannelType channel,
            UUID tenantId,
            UUID accountId,
            UUID messageId,
            StatusType status,
            String details,
            String trackingData,
            Instant statusTime,
            String appId
    ) {
        this(channel, tenantId, accountId, messageId, status, details, trackingData, statusTime.toEpochMilli(), appId);
    }
}
