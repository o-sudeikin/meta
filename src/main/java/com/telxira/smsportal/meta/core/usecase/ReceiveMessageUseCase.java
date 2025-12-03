package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.usecase.tenancy.MetaTargetUseCase;
import jakarta.persistence.PersistenceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

import static com.telxira.smsportal.meta.expose.StatusType.DELIVERED;

@Slf4j
@RequiredArgsConstructor
public class ReceiveMessageUseCase {

    private final MetaTargetUseCase metaTargetUseCase;
    private final TrackingDataResolvingUseCase trackingDataResolver;
    private final MetaMessageRepository messageRepository;
    private final List<ChannelMediaReceiver> mediaReceivers;

    @Transactional
    public Mono<MetaMessage> receive(MetaPhoneNumber phoneNumber, MetaMessage message) {
        try {
            final var destination = message.metaDestination();

            MetaTarget target = metaTargetUseCase.findByAccountAndDestination(phoneNumber, destination)
                    .orElseGet(() -> metaTargetUseCase.create(phoneNumber, destination));

            MetaMessage preparedMessage = message
                    .externalId(UUID.randomUUID())
                    .target(target)
                    .trackingData(trackingDataResolver.resolveTrackingData(message));
            MetaMessage savedMessage = messageRepository.save(preparedMessage);
            metaTargetUseCase.setReceivedMessageAsLastActivity(target, message);
            if (savedMessage instanceof MetaMediaMessage mediaMessage) {
                var foundReceiver = mediaReceivers.stream().filter(receiver -> receiver.channel() == phoneNumber.account().channel()).findFirst();
                if (foundReceiver.isPresent()) {
                    return foundReceiver.get()
                            .receiveMedia(phoneNumber, mediaMessage)
                            .map(this::saveAsDelivered);
                } else {
                    log.error("Cannot receive {} media for message {}", phoneNumber.account().channel(), savedMessage.externalId());
                }
            } else {
                return Mono.just(saveAsDelivered(message));
            }
            return Mono.just(savedMessage);
        } catch (PersistenceException e) {
            log.error("Cannot persist and schedule message {} to send via WhatsApp", message, e);
        }
        return Mono.empty();
    }

    private MetaMessage saveAsDelivered(MetaMessage message) {
        return messageRepository.save(
                message.recentStatus(DELIVERED).statusDetails(null)
        );
    }

    public interface ChannelMediaReceiver {

        ChannelType channel();

        Mono<MetaMessage> receiveMedia(MetaPhoneNumber phoneNumber, MetaMediaMessage message);
    }
}
