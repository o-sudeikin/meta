package com.telxira.smsportal.meta.core.usecase.tenancy;

import com.telxira.smsportal.meta.core.model.MetaDestination;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MetaTargetRepository;
import com.telxira.smsportal.meta.inbound.event.MetaTargetCreatedEvent;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.UUID;

@AllArgsConstructor
public class MetaTargetUseCase {

    private final MetaTargetRepository targetRepository;
    private final ApplicationEventPublisher publisher;

    public Mono<MetaTarget> getByAccountIdAndId(UUID accountId, UUID id) {
        return Mono.justOrEmpty(targetRepository.findByAccountExternalIdAndExternalId(accountId, id));
    }

    public Optional<MetaTarget> findByAccountAndDestination(MetaPhoneNumber phoneNumber, MetaDestination destination) {
        return targetRepository.findByPhoneNumberAndDestination(phoneNumber, destination);
    }

    @Transactional
    public void deleteByAccountExternalIdAndExternalId(UUID accountId, UUID targetId) {
        targetRepository.deleteByAccountExternalIdAndExternalId(accountId, targetId);
    }

    public void setSentMessageAsLastActivity(MetaTarget target, MetaMessage message) {
        targetRepository.update(target.lastActivity(message.updatedAt()));
    }

    public void setReceivedMessageAsLastActivity(MetaTarget target, MetaMessage message) {
        targetRepository.update(target
                .lastActivity(message.updatedAt())
                .lastMessageReceivedDate(message.updatedAt()));
    }

    public MetaTarget create(MetaPhoneNumber phoneNumber, MetaDestination destination) {
        MetaTarget target = targetRepository.update(
                new MetaTarget()
                        .externalId(UUID.randomUUID())
                        .phoneNumber(phoneNumber)
                        .metaDestination(destination)
        );

        publisher.publishEvent(new MetaTargetCreatedEvent(target));
        return target;
    }
}
