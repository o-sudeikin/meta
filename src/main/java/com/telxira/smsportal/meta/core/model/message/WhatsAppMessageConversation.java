package com.telxira.smsportal.meta.core.model.message;

import com.telxira.smsportal.meta.expose.ConversationCategory;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.Instant;

import static jakarta.persistence.EnumType.STRING;

@Accessors(fluent = true, chain = true)
@Data
@Embeddable
public class WhatsAppMessageConversation {

    @NotNull
    private String id;

    @NotNull
    @Enumerated(STRING)
    private ConversationCategory category;

    private Instant expirationTimestamp;
}
