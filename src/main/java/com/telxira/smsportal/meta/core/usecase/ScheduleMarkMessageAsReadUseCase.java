package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.require.MetaMessageStatusRepository;
import com.telxira.smsportal.meta.expose.IncomingMessageStatusData;
import com.telxira.smsportal.meta.inbound.event.MarkMessageAsReadEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static com.telxira.smsportal.meta.expose.StatusType.READ;


@Slf4j
@RequiredArgsConstructor
public class ScheduleMarkMessageAsReadUseCase {

    private final MetaMessageRepository messageRepository;
    private final MetaMessageStatusRepository statusRepository;
    private final ApplicationEventPublisher publisher;

    public Optional<MetaMessageStatus> schedule(IncomingMessageStatusData input) {
        UUID messageExternalId = input.messageId();
        Optional<? extends MetaMessage> message = messageRepository.findByExternalId(messageExternalId);
        if (message.isPresent() && input.accountId().equals(message.get().accountExternalId())) {
            if (message.get().recentStatus() == READ) {
                log.info("Message {} is already marked as read. Skipping.", messageExternalId);
                return Optional.empty();
            }
            MetaMessageStatus savedStatus = statusRepository.save(
                    new MetaMessageStatus()
                            .message(message.get())
                            .messageStatus(input.status())
            );
            publisher.publishEvent(new MarkMessageAsReadEvent(savedStatus));
            return Optional.of(savedStatus);
        }
        log.warn(
                "Cannot find message {} associated with account {} to set status: {}",
                messageExternalId, input.accountId(), input.status()
        );
        return Optional.empty();
    }
}
