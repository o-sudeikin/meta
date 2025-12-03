package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.require.MetaMessageStatusRepository;
import com.telxira.smsportal.meta.expose.StatusType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

import static java.util.Comparator.comparingInt;

@Slf4j
@RequiredArgsConstructor
public class UpdateRecentStatusUseCase {

    private final MetaMessageStatusRepository statusRepository;
    private final MetaMessageRepository messageRepository;

    public void updateRecentStatus(MetaMessage message) {
        resolveRecentStatus(message.id()).ifPresent(status -> {
            updateRecentStatus(message, status.messageStatus(), status.details());
        });
    }

    public void updateRecentStatus(MetaMessage message, StatusType newStatus, String newStatusDetails) {
        if (message.recentStatus().order() < newStatus.order()) {
            log.info("Setting recent status of message {} to {}", message.externalId(), newStatus);
            messageRepository.save(message.recentStatus(newStatus).statusDetails(newStatusDetails));
        }
    }

    public void updateRecentStatus(MetaMessage message, StatusType newStatus) {
        updateRecentStatus(message, newStatus, null);
    }

    private Optional<MetaMessageStatus> resolveRecentStatus(Long messageId) {
        return statusRepository.findAllByMessageId(messageId).stream()
                .max(comparingInt(ms -> ms.messageStatus().order()));
    }
}
