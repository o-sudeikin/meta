package com.telxira.smsportal.meta.inbound.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.inbound.event.ReceiveWhatsAppMessageEvent;
import com.telxira.smsportal.meta.inbound.event.RegisterMessengerMessageStatusEvent;
import com.telxira.smsportal.meta.inbound.event.RegisterWhatsAppMessageStatusEvent;
import com.telxira.smsportal.meta.inbound.event.RegisterWhatsAppTemplateStatusEvent;
import com.telxira.smsportal.meta.inbound.rest.model.WebhookPayload;
import com.telxira.smsportal.meta.inbound.rest.model.WhatsAppWebhookPayload;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.WatermarkBasedMessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.model.MessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MetaMessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateStatusData;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.util.CollectionUtils.isEmpty;

@Slf4j
@RequiredArgsConstructor
public class WebhookPayloadHandler {

    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository;
    private final MetaAccountEntityRepository accountRepository;
    private final ObjectMapper metaObjectMapper;
    private final ApplicationEventPublisher publisher;
    private final List<ChannelWebhookPayloadHandler> handlers;

    @SneakyThrows
    public void handle(String jsonPayload) {
        log.info("Handing raw payload: {}", jsonPayload);
        WebhookPayload payload = metaObjectMapper.readValue(jsonPayload, WebhookPayload.class);
        log.info("Handing payload: {}", payload);
        Optional<ChannelWebhookPayloadHandler> foundHandler = handlers.stream()
                .filter(handler -> handler.accept(payload))
                .findFirst();
        if (foundHandler.isEmpty()) {
            log.warn("Handler not found for payload type: {}", payload.getClass().getSimpleName());
            return;
        }
        MetaAccount metaAccount = findMetaAccount(payload);
        if (metaAccount == null) {
            return;
        }
        ChannelWebhookPayloadHandler handler = foundHandler.get();
        Set<MetaMessage> messages = handler.getMessages(metaAccount.businessAccountId(), payload);
        Set<MessageStatusData> messageStatuses = handler.getMessageStatuses(payload);
        Set<WhatsAppTemplateStatusData> templateStatuses = handler.getTemplateStatuses(payload);
        if (isEmpty(messages) && isEmpty(messageStatuses) && isEmpty(templateStatuses)) {
            log.warn("Nothing to handle from {} payload: {}", payload.getClass().getSimpleName(), jsonPayload);
            return;
        }
        handleMessages(messages);
        handleMessageStatuses(extract(messageStatuses, MetaMessageStatusData.class));
        handleOldMessengerMessageStatuses(extract(messageStatuses, WatermarkBasedMessageStatusData.class));
        handleTemplateStatuses(templateStatuses);
    }

    private MetaAccount findMetaAccount(WebhookPayload payload) {
        WhatsAppWebhookPayload whatsAppPayload = (WhatsAppWebhookPayload) payload;
        WhatsAppWebhookPayload.Entry businessAccountId = whatsAppPayload.entry().get(0);
        Optional<MetaAccount> metaAccountOptional = accountRepository.findByBusinessAccountId(businessAccountId.id());
        if (metaAccountOptional.isPresent()) {
            return metaAccountOptional.get();
        } else {
            log.warn("Cannot find account with given ID: {} ", businessAccountId);
        }
        if (businessAccountId.changes() == null || businessAccountId.changes().isEmpty()) {
            return null;
        }
        WhatsAppWebhookPayload.Entry.Change.Value value = businessAccountId.changes().get(0).value();
        Optional<MetaPhoneNumber> bySource = phoneNumberEntityRepository.findBySource(value.metadata().phoneNumberId());
        if (bySource.isPresent()) {
            return bySource.get().account();
        } else {
            log.warn("Cannot find phone number: {} in database.", value.metadata().phoneNumberId());
        }
        return null;
    }

    private <T extends MessageStatusData> Set<T> extract(Set<MessageStatusData> messageStatuses, Class<T> type) {
        return messageStatuses.stream().filter(type::isInstance).map(type::cast).collect(Collectors.toSet());
    }

    private void handleMessageStatuses(Set<MetaMessageStatusData> statuses) {
        statuses.stream()
                .peek(status -> log.info("Handling status {} for message {}", status.status(), status.metaMessageId()))
                .forEach(status -> publisher.publishEvent(new RegisterWhatsAppMessageStatusEvent(status)));
    }

    private void handleOldMessengerMessageStatuses(Set<WatermarkBasedMessageStatusData> statuses) {
        statuses.stream()
                .peek(status -> log.info("Handling status {} for messages until {}", status.status(), status.watermark()))
                .forEach(status -> publisher.publishEvent(new RegisterMessengerMessageStatusEvent(status)));
    }

    private void handleMessages(Set<MetaMessage> messages) {
        messages.stream()
                .peek(message -> log.info("Handling received message {}: {}", message.metaMessageId(), message))
                .forEach(message -> publisher.publishEvent(new ReceiveWhatsAppMessageEvent(message)));
    }

    private void handleTemplateStatuses(Set<WhatsAppTemplateStatusData> templateStatusData) {
        templateStatusData.stream()
                .peek(status -> log.info("Handling template status {} for template {}", status.event(), status.messageTemplateName()))
                .forEach(status -> publisher.publishEvent(new RegisterWhatsAppTemplateStatusEvent(status)));
    }

    public interface ChannelWebhookPayloadHandler {

        Set<MessageStatusData> getMessageStatuses(WebhookPayload payload);

        Set<MetaMessage> getMessages(String businessAccountId, WebhookPayload payload);

        Set<WhatsAppTemplateStatusData> getTemplateStatuses(WebhookPayload payload);

        boolean accept(WebhookPayload payload);
    }
}
