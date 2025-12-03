package com.telxira.smsportal.meta.expose;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.expose.typed.*;
import com.telxira.smsportal.meta.expose.typed.template.WhatsAppTemplateMessageDataPayload;
import lombok.*;

import java.util.UUID;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.EXISTING_PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;
import static lombok.AccessLevel.PRIVATE;

@ToString
@Getter
@Builder
@AllArgsConstructor(access = PRIVATE)
@NoArgsConstructor
public final class OutgoingMessageData {

    @JsonProperty("accountId")
    private UUID phoneNumberId;

    @JsonProperty("clientMessageUniqueId")
    private UUID messageId;

    private String destination;

    private String trackingData;

    private Payload message;

    private Long campaignId;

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
            @JsonSubTypes.Type(value = OutgoingInteractiveMessageDataPayload.class, name = "interactive"),
            @JsonSubTypes.Type(value = WhatsAppTemplateMessageDataPayload.class, name = "template_whatsapp"),
            @JsonSubTypes.Type(value = MessengerTemplateMessageData.class, name = "template[messenger]")
    })
    public interface Payload {
        MessageType getType();
    }

}
