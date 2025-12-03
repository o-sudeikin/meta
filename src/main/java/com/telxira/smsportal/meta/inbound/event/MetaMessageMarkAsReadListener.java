package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.usecase.ConfirmMarkMessageAsReadUseCase;
import com.telxira.smsportal.meta.core.usecase.MarkMessageAsReadUseCase;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import reactor.core.publisher.Sinks;

import java.time.Duration;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static java.time.Instant.now;
import static reactor.core.publisher.Sinks.EmitFailureHandler.busyLooping;

@Slf4j
@RequiredArgsConstructor
public class MetaMessageMarkAsReadListener {

    private final MarkMessageAsReadUseCase sender;
    private final ConfirmMarkMessageAsReadUseCase confirmer;
    private final ApplicationEventPublisher publisher;

    private final Sinks.Many<MetaMessageStatus> statusSink = Sinks.many().multicast().onBackpressureBuffer();

    @Async
    @EventListener
    public void handleMarkWhatsAppMessageAsReadEvent(MarkMessageAsReadEvent event) {
        statusSink.emitNext(event.status(), busyLooping(Duration.ofSeconds(5)));
    }

    @Async
    @EventListener
    public void handleSendWhatsAppMessageResponseEvent(MarkMessageAsReadResponseEvent event) {
        MetaMessageStatus status = event.status();
        String metaMessageId = status.message().metaMessageId();
        Boolean success = event.response().getSuccess();
        var error = event.response().getError();
        if (success == TRUE) {
            confirmer.updateStatus(status);
        } else if (success == FALSE) {
            log.error("Marking message {} as read finished unsuccessfully", metaMessageId);
        } else if (error != null) {
            log.error(
                    "An error occurred during marking message {} as read: {}",
                    metaMessageId, error.getMessage()
            );
        } else {
            log.warn("Cannot properly handle event: {}", event);
        }
    }

    @PostConstruct
    private void consumeEvents() {
        statusSink.asFlux()
                .subscribe(
                        status -> sender.send(status.message()).subscribe(
                                response -> {
                                    log.info("Response for marking message {} as read: {}", status.message().metaMessageId(), response);
                                    publisher.publishEvent(
                                            new MarkMessageAsReadResponseEvent(
                                                    status.statusTimestamp(now()), response
                                            )
                                    );
                                }
                        )
                );
    }
}
