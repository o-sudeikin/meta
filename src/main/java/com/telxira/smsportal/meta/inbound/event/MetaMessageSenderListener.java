package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.usecase.RegisterMessageStatusUseCase;
import com.telxira.smsportal.meta.core.usecase.SendMessageStatusUseCase;
import com.telxira.smsportal.meta.core.usecase.SendMessageUseCase;
import com.telxira.smsportal.meta.core.usecase.UpdateRecentStatusUseCase;
import com.telxira.smsportal.meta.outbound.meta.model.MessageResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.time.Instant;

import static com.telxira.smsportal.meta.expose.StatusInfo.failed;
import static com.telxira.smsportal.meta.expose.StatusType.FAILED;
import static com.telxira.smsportal.meta.expose.StatusType.NEW;
import static reactor.core.publisher.Sinks.EmitFailureHandler.busyLooping;

@Slf4j
@RequiredArgsConstructor
public class MetaMessageSenderListener {

    private final SendMessageUseCase messageSender;
    private final ApplicationEventPublisher publisher;
    private final RegisterMessageStatusUseCase register;
    private final UpdateRecentStatusUseCase updater;
    private final SendMessageStatusUseCase statusSender;

    private final Sinks.Many<MetaMessage> messageSink = Sinks.many().multicast().onBackpressureBuffer();

    @Async
    @EventListener
    public void handleSendWhatsAppMessageEvent(SendWhatsAppMessageEvent event) {
        messageSink.emitNext(event.message(), busyLooping(Duration.ofSeconds(5)));
    }

    @Async
    @EventListener
    public void handleSendMessageResponseEvent(SendMessageResponseEvent event) {
        if (event.response().hasError()) {
            handleFailure(event.message(), event.response().getError().getMessage());
        } else {
            handleSuccess(event.message(), event.response());
        }
    }

    private void handleSuccess(MetaMessage message, MessageResponse response) {
        register.registerMetaMessageId(message.id(), response.getMessageId())
                .ifPresentOrElse(
                        updatedMessage -> updater.updateRecentStatus(updatedMessage, NEW),
                        () -> log.warn(
                                "Could not register Meta message ID for message {}: {} ",
                                message, response
                        )
                );
    }

    private void handleFailure(MetaMessage message, String reason) {
        updater.updateRecentStatus(message, FAILED, reason);
        statusSender.sendStatus(message, failed(reason, Instant.now()));
    }

    @PostConstruct
    private void consumeMessages() {
        messageSink.asFlux()
                .subscribe(
                        message -> messageSender.send(message).subscribe(response -> {
                                    log.info("Response for the message: {}: {}", message, response);
                                    publisher.publishEvent(
                                            new SendMessageResponseEvent(message, response)
                                    );
                                }
                        )
                );
    }
}
