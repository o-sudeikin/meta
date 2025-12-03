package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.ReceiveMessageBuilder;
import com.telxira.smsportal.meta.core.usecase.NormalizePhoneNumberUseCase;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.inbound.rest.model.WebhookPayload;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload;
import com.telxira.smsportal.meta.outbound.meta.model.MessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MetaMessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateStatusData;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.expose.StatusType.PARTIALLY_DELIVERED;
import static java.util.Objects.nonNull;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toSet;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;
import static org.apache.commons.lang3.StringUtils.firstNonBlank;

@Slf4j
@RequiredArgsConstructor
public class WhatsAppWebhookPayloadHandler implements WebhookPayloadHandler.ChannelWebhookPayloadHandler {

    private final Map<MessageType, ReceiveMessageBuilder> builders;
    private final NormalizePhoneNumberUseCase normalizer;
    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository;

    @Override
    public Set<MessageStatusData> getMessageStatuses(WebhookPayload payload) {
        WhatsAppWebhookPayload whatsAppPayload = (WhatsAppWebhookPayload) payload;
        return whatsAppPayload.entry().stream()
                .map(WhatsAppWebhookPayload.Entry::changes)
                .flatMap(Collection::stream)
                .map(WhatsAppWebhookPayload.Entry.Change::value)
                .map(WhatsAppWebhookPayload.Entry.Change.Value::statuses)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .map(status -> MetaMessageStatusData.builder()
                        .metaMessageId(status.id())
                        .status(StatusType.decode(status.status()))
                        .details(getErrorsDetails(status))
                        .timestamp(status.timestamp())
                        .conversation(getConversation(status))
                        .build())
                .collect(toSet());
    }

    @Override
    public Set<MetaMessage> getMessages(String businessAccountId, WebhookPayload payload) {
        WhatsAppWebhookPayload whatsAppPayload = (WhatsAppWebhookPayload) payload;
        Set<MetaMessage> messages = new HashSet<>();
        for (WhatsAppWebhookPayload.Entry entry : whatsAppPayload.entry()) {
            if (!businessAccountId.equals(entry.id())) {
                log.warn(
                        "Account has different businessAccountId = {} than provided = {}",
                        businessAccountId, entry.id()
                );
                continue;
            }
            for (WhatsAppWebhookPayload.Entry.Change change : entry.changes()) {
                WhatsAppWebhookPayload.Entry.Change.Value value = change.value();

                if (value.metadata() == null) {
                    //Possible response for template registration status
                    log.warn("Received payload don't have metadata.");
                    continue;
                }
                Optional<MetaPhoneNumber> bySource = phoneNumberEntityRepository.findBySource(value.metadata().phoneNumberId());

                if (bySource.isEmpty()) {
                    log.warn(
                            "Phone number (source): {}  not found in database.", value.metadata().phoneNumberId()
                    );
                    continue;
                }

                for (WhatsAppWebhookPayload.Entry.Change.Value.Message message : emptyIfNull(value.messages())) {
                    ReceiveMessageBuilder builder = builders.get(message.type());
                    if (builder != null) {
                        log.info("Receiving {} message: {}", message.type(), message);
                        messages.add(
                                builder.buildMessage(message)
                                        .target(
                                                new MetaTarget()
                                                        .metaDestination(normalizer.normalizePhoneNumber(message.from()))
                                                        .phoneNumber(bySource.get())
                                        )
                                        .metaMessageId(message.id())
                                        .metaMessageContextId(nonNull(message.context()) ? message.context().id() : null)
                                        .messageTimestamp(message.timestamp())
                                        .direction(INCOMING)
                                        .recentStatus(PARTIALLY_DELIVERED)
                        );
                    } else {
                        log.error("Cannot receive {} message: {}", message.type(), message);
                    }
                }
            }
        }
        return messages;
    }

    @Override
    public Set<WhatsAppTemplateStatusData> getTemplateStatuses(WebhookPayload payload) {
        WhatsAppWebhookPayload whatsAppPayload = (WhatsAppWebhookPayload) payload;
        return whatsAppPayload.entry().stream()
                .flatMap(entry -> entry.changes().stream()
                        .map(WhatsAppWebhookPayload.Entry.Change::value)
                        .filter(value -> value.event() != null)
                        .filter(value -> value.messageTemplateName() != null)
                        .map(value -> WhatsAppTemplateStatusData.builder()
                                .businessAccountId(entry.id())
                                .event(value.event())
                                .messageTemplateName(value.messageTemplateName())
                                .reason(value.reason())
                                .build()
                        )
                )
                .collect(toSet());
    }

    @Override
    public boolean accept(WebhookPayload payload) {
        return payload instanceof WhatsAppWebhookPayload;
    }

    private static String getErrorsDetails(WhatsAppWebhookPayload.Entry.Change.Value.Status status) {
        if (status.errors() == null) {
            return null;
        }
        return status.errors().stream()
                .map(WhatsAppWebhookPayloadHandler::getErrorDetails)
                .filter(StringUtils::isNotBlank)
                .collect(joining(" | "));
    }

    private static String getErrorDetails(WhatsAppWebhookPayload.Entry.Change.Value.ErrorInfo error) {
        var errorData = error.errorData();
        return errorData != null
                ? firstNonBlank(errorData.details(), error.message(), error.title())
                : firstNonBlank(error.message(), error.title());
    }

    private static MetaMessageStatusData.Conversation getConversation(WhatsAppWebhookPayload.Entry.Change.Value.Status status) {
        return Optional.ofNullable(status.conversation())
                .map(conversation -> MetaMessageStatusData.Conversation.builder()
                        .id(conversation.id())
                        .expirationTimestamp(conversation.expirationTimestamp())
                        .category(ConversationCategory.decode(conversation.origin().type()))
                        .build())
                .orElse(null);
    }
}
