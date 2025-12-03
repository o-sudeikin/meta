package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.inbound.event.DeleteMediaFromStorageEvent;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;

@Slf4j
@RequiredArgsConstructor
public class DeleteMessageUseCase {

    private final MetaMessageRepository messageRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public void deleteMessage(UUID accountExternalId, UUID targetExternalId, UUID messageExternalId) {
        messageRepository.findByExternalIds(accountExternalId, targetExternalId, messageExternalId).ifPresentOrElse(
                message -> {
                    if (messageRepository.deleteByExternalId(messageExternalId)) {
                        log.info("Message {} deleted", messageExternalId);
                        if (message.direction() == INCOMING && message instanceof MetaMediaMessage mediaMessage) {
                            log.info("Requesting media delete for message {}", messageExternalId);
                            publisher.publishEvent(new DeleteMediaFromStorageEvent(mediaMessage));
                        }
                    }
                },
                () -> log.info("Message {} does not exist", messageExternalId)
        );
    }
}
