package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTargetUseCase;
import com.telxira.smsportal.meta.expose.StatusType;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class SaveRejectedMessageUseCase {

    private final MetaTargetUseCase metaTargetUseCase;
    private final MetaMessageRepository messageRepository;

    public <T extends MetaMessage> Optional<MetaMessage> saveRejectedMessage(MetaPhoneNumber phoneNumber, T message) {
        try {
            final var destination = message.metaDestination();

            MetaTarget target = metaTargetUseCase.findByAccountAndDestination(phoneNumber, destination)
                    .orElseGet(() -> metaTargetUseCase.create(phoneNumber, destination));
            message.recentStatus(StatusType.REJECTED);
            MetaMessage savedMessage = messageRepository.save(message.target(target));
            return Optional.of(savedMessage);
        } catch (PersistenceException e) {
            log.error("Cannot persist rejected message", e);
        }
        return Optional.empty();
    }
}
