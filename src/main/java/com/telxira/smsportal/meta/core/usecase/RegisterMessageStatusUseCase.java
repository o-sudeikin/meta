package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.WhatsAppMessageConversation;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.require.MetaMessageStatusRepository;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.WatermarkBasedMessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MetaMessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.TtlExpiredStatusData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

import static com.telxira.smsportal.meta.expose.StatusType.*;
import static org.apache.commons.collections4.CollectionUtils.emptyIfNull;

@Slf4j
@RequiredArgsConstructor
public class RegisterMessageStatusUseCase {

    private final MetaMessageRepository messageRepository;
    private final MetaMessageStatusRepository statusRepository;

    public Optional<MetaMessage> registerMetaMessageId(Long messageId, String metaMessageId) {
        Optional<? extends MetaMessage> message = messageRepository.findById(messageId);
        if (message.isPresent()) {
            MetaMessage modified = message.get().metaMessageId(metaMessageId);
            return Optional.of(messageRepository.save(modified));
        }
        return Optional.empty();
    }

    public Optional<MetaMessageStatus> saveStatus(MetaMessageStatusData status) {
        String metaMessageId = status.metaMessageId();
        Optional<? extends MetaMessage> message = messageRepository.findByMetaMessageId(metaMessageId);
        if (message.isPresent()) {
            return Optional.of(
                    statusRepository.save(
                            new MetaMessageStatus()
                                    .message(message.get())
                                    .messageStatus(status.status())
                                    .details(status.details())
                                    .statusTimestamp(status.timestamp())
                                    .conversation(getConversation(status))
                    )
            );
        }
        log.warn("Cannot find message {} to set status: {}", status.metaMessageId(), status.status());
        return Optional.empty();
    }

    public List<MetaMessageStatus> saveStatus(WatermarkBasedMessageStatusData status) {
        List<? extends MetaMessage> messages = messageRepository
                .findMessagesInRecentStatusesBySourceAndDestinationAndStatusBefore(
                        resolveRecentStatuses(status.status()),
                        status.senderId(),
                        status.recipientId(),
                        status.watermark()
                );
        return emptyIfNull(messages).stream().map(message ->
                statusRepository.save(
                        new MetaMessageStatus()
                                .message(message)
                                .messageStatus(status.status())
                                .statusTimestamp(status.watermark())
                )
        ).toList();
    }

    public Optional<MetaMessageStatus> saveStatus(TtlExpiredStatusData event) {
        String metaMessageTrackingData = event.trackingData();
        Optional<? extends MetaMessage> message = messageRepository.findByTrackingData(metaMessageTrackingData);

        if (message.isPresent() && message.get().recentStatus() == TTL_EXPIRED) {
            log.info("Message {} has expired. skipping.", metaMessageTrackingData);
            return Optional.empty();
        }

        if (message.isPresent()) {
            return Optional.of(
                    statusRepository.save(
                            new MetaMessageStatus()
                                    .message(message.get())
                                    .messageStatus(event.status())
                                    .details(event.details())
                                    .statusTimestamp(event.timestamp())
                    )
            );
        }
        log.warn("Cannot find message {} to set status: {}", event.trackingData(), event.status());
        return Optional.empty();
    }

    private List<StatusType> resolveRecentStatuses(StatusType status) {
        return switch (status) {
            case DELIVERED -> List.of(NEW);
            case READ -> List.of(NEW, DELIVERED);
            default -> throw new IllegalStateException("Unknown status: " + status);
        };
    }

    private static WhatsAppMessageConversation getConversation(MetaMessageStatusData status) {
        return Optional.ofNullable(status.conversation())
                .map(conversation -> new WhatsAppMessageConversation()
                        .id(conversation.id())
                        .expirationTimestamp(conversation.expirationTimestamp())
                        .category(conversation.category()))
                .orElse(null);
    }
}
