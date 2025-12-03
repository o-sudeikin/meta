package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTargetUseCase;
import com.telxira.smsportal.meta.inbound.event.SendWhatsAppMessageEvent;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;


@Slf4j
@RequiredArgsConstructor
public class ScheduleMessageUseCase {

    private final MetaTargetUseCase metaTargetUseCase;
    private final MetaMessageRepository messageRepository;
    private final ApplicationEventPublisher publisher;

    public <T extends MetaMessage> Optional<MetaMessage> schedule(MetaPhoneNumber phoneNumber, T message) {
        try {
            final var destination = message.metaDestination();

            MetaTarget target = metaTargetUseCase.findByAccountAndDestination(phoneNumber, destination)
                    .orElseGet(() -> metaTargetUseCase.create(phoneNumber, destination));
            MetaMessage savedMessage = messageRepository.save(message.target(target));
            metaTargetUseCase.setSentMessageAsLastActivity(target, message);
            publisher.publishEvent(new SendWhatsAppMessageEvent(savedMessage));
            return Optional.of(savedMessage);
        } catch (PersistenceException e) {
            log.error("Cannot persist and schedule message {} to send via WhatsApp", message, e);
        }
        return Optional.empty();
    }

}
