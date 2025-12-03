package com.telxira.smsportal.meta.expose;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.expose.typed.*;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateMessageDataPayload;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.EXISTING_PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;

public record IncomingMessageData(
        ChannelType channel,

        UUID tenantId,

        UUID accountId,

        @JsonProperty("clientMessageUniqueId")
        UUID messageId,

        String destination,

        String trackingData,

        Long messageTime,

        Payload message,

        @JsonIgnore
        String appId,

        UUID targetId
) implements MessagingSystem.QueueMessage {

    @Builder
    public IncomingMessageData(
            ChannelType channel,
            UUID tenantId,
            UUID accountId,
            UUID messageId,
            String destination,
            String trackingData,
            Instant messageTime,
            Payload message,
            String appId,
            UUID targetId
    ) {
        this(channel, tenantId, accountId, messageId, destination, trackingData, messageTime.toEpochMilli(), message, appId, targetId);
    }

    @JsonTypeInfo(
            use = NAME,
            include = EXISTING_PROPERTY,
            property = "type",
            visible = true
    )
    @JsonSubTypes({
            @JsonSubTypes.Type(value = TextMessageDataPayload.class, name = "text"),
            @JsonSubTypes.Type(value = ImageMessageDataPayload.class, name = "image"),
            @JsonSubTypes.Type(value = VideoMessageDataPayload.class, name = "video"),
            @JsonSubTypes.Type(value = DocumentMessageDataPayload.class, name = "document"),
            @JsonSubTypes.Type(value = LocationMessageDataPayload.class, name = "location"),
            @JsonSubTypes.Type(value = IncomingInteractiveMessageDataPayload.class, name = "interactive"),
            @JsonSubTypes.Type(value = WhatsAppTemplateMessageDataPayload.class, name = "template")
    })
    public interface Payload {
        MessageType getType();
    }
}
