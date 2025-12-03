package com.telxira.smsportal.meta.expose;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.telxira.smsportal.meta.core.model.ChannelType;
import lombok.Builder;

import java.util.UUID;

@Builder
public record IncomingMessageStatusData(

        ChannelType channel,

        UUID accountId,

        @JsonProperty("clientMessageUniqueId")
        UUID messageId,

        @JsonProperty("messageStatus")
        StatusType status
) {
    // empty by design
}
