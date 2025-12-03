package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatusEvent;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.expose.OutgoingMessageStatusData;
import com.telxira.smsportal.meta.expose.StatusInfo;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.messaging.FallbackStatusEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

import static com.telxira.smsportal.meta.core.model.CloudEventType.OUTGOING_MESSAGE_STATUS;

@Slf4j
@RequiredArgsConstructor
public class SendMessageStatusUseCase {

    private final MessagingSystem messagingSystem;
    private final String getStatusQueueRoutingKey;
    private final FallbackStatusEventPublisher fallbackStatusEventPublisher;

    public void sendStatus(MetaMessage message, StatusInfo status) {
        if (message != null) {
            sendMessageStatus(message, status);
        } else {
            sendBasicInfo(status);
        }
    }

    private void sendMessageStatus(MetaMessage message, StatusInfo status) {
        if (message.trackingData() != null && !StatusType.TTL_EXPIRED.equals(status.status())) {
            log.info("Sending to kafka, for message {}, with trackingData: {}", message.externalId(), message.trackingData());
            fallbackStatusEventPublisher.send(buildStatusEvent(message, status));
        }

        if (message.isCampaignMessage()) {
            log.info("Skipping sending message status for campaign message: {}", message.externalId());
            return;
        }

        messagingSystem.send(
                getStatusQueueRoutingKey,
                OUTGOING_MESSAGE_STATUS,
                OutgoingMessageStatusData.builder()
                        .channel(message.channel())
                        .tenantId(message.tenantExternalId())
                        .accountId(message.accountExternalId())
                        .messageId(message.externalId())
                        .status(status.status())
                        .details(status.details())
                        .trackingData(message.trackingData())
                        .statusTime(status.timestamp())
                        .appId(message.phoneNumber().account().appId())
                        .build()
        );
    }

    private void sendBasicInfo(StatusInfo status) {
        messagingSystem.send(
                getStatusQueueRoutingKey,
                OUTGOING_MESSAGE_STATUS,
                OutgoingMessageStatusData.builder()
                        .status(status.status())
                        .details(status.details())
                        .statusTime(status.timestamp())
                        .build()
        );
    }

    protected MetaMessageStatusEvent buildStatusEvent(MetaMessage message, StatusInfo status) {
        return new MetaMessageStatusEvent(
                message.channel(),
                message.metaMessageId(),
                message.trackingData(),
                status.status(),
                Instant.now());
    }
}
