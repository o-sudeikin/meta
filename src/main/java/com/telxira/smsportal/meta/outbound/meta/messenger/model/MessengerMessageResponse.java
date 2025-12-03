package com.telxira.smsportal.meta.outbound.meta.messenger.model;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Builder;

@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record MessengerMessageResponse(
        String recipientId,
        String messageId
) {

}
