package com.telxira.smsportal.meta.inbound.rest.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.EXISTING_PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;
import static com.telxira.smsportal.meta.inbound.rest.model.WebhookPayload.WebhookPayloadType.*;

@JsonTypeInfo(
        use = NAME,
        include = EXISTING_PROPERTY,
        property = "object",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = WhatsAppWebhookPayload.class, name = WHATSAPP),
        @JsonSubTypes.Type(value = MessengerAndInstagramWebhookPayload.class, name = MESSENGER),
        @JsonSubTypes.Type(value = MessengerAndInstagramWebhookPayload.class, name = INSTAGRAM)
})
public interface WebhookPayload {

    String object();

    final class WebhookPayloadType {
        public static final String WHATSAPP = "whatsapp_business_account";
        public static final String MESSENGER = "page";
        public static final String INSTAGRAM = "instagram";
    }
}
