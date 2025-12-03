package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase;
import com.telxira.smsportal.meta.core.usecase.ReceiveMessageUseCase;
import com.telxira.smsportal.meta.expose.IncomingMessageData;
import com.telxira.smsportal.meta.outbound.messaging.IncomingMessageDataPayloadBuilder;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static com.telxira.smsportal.meta.core.model.CloudEventType.INCOMING_MESSAGE;
import static reactor.core.publisher.Sinks.EmitFailureHandler.busyLooping;

@Slf4j
@RequiredArgsConstructor
public class MetaMessageReceiverListener {

    private final AcceptMessageUseCase acceptor;
    private final ReceiveMessageUseCase receiver;
    private final List<IncomingMessageDataPayloadBuilder> builders;
    private final MessagingSystem messagingSystem;
    private final String receiveMessageQueueRoutingKey;

    private final Sinks.Many<MetaMessage> messageSink = Sinks.many().multicast().onBackpressureBuffer();

    @Async
    @EventListener
    public void handleReceiveWhatsAppMessageEvent(ReceiveWhatsAppMessageEvent event) {
        log.info("Handling received event: {}", event);
        messageSink.emitNext(event.message(), busyLooping(Duration.ofSeconds(5)));
    }

    @PostConstruct
    private void consumeMessages() {
        messageSink.asFlux()
                .subscribe(
                        message -> {
                            try {
                                log.info("Consuming received message: {}", message);
                                var checkResult = acceptor.canProceed(message.phoneNumber(), message);
                                if (checkResult.canProceed()) {
                                    log.info("Receiving message: {}", message);
                                    receiver.receive(checkResult.phoneNumberToProceedWith(), message).subscribe(receivedMessage -> {
                                        Optional<IncomingMessageDataPayloadBuilder> builder
                                                = builders.stream().filter(it -> it.accept(receivedMessage)).findFirst();
                                        if (builder.isPresent()) {
                                            messagingSystem.send(
                                                    receiveMessageQueueRoutingKey,
                                                    INCOMING_MESSAGE,
                                                    IncomingMessageData.builder()
                                                            .channel(receivedMessage.channel())
                                                            .tenantId(receivedMessage.tenantExternalId())
                                                            .accountId(receivedMessage.accountExternalId())
                                                            .messageId(receivedMessage.externalId())
                                                            .destination(receivedMessage.destination())
                                                            .trackingData(receivedMessage.trackingData())
                                                            .messageTime(receivedMessage.createdAt())
                                                            .message(builder.get().buildFrom(receivedMessage))
                                                            .appId(receivedMessage.phoneNumber().account().appId())
                                                            .targetId(receivedMessage.target().externalId())
                                                            .build()
                                            );
                                        } else {
                                            log.error("Cannot send received message: {}", message);
                                        }
                                    });
                                }
                            } catch (Exception e) {
                                log.error("Could not consume received message", e);
                            }
                        },
                        error -> log.error("Could not consume received message", error)
                );
    }
}
