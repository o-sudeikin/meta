package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.usecase.RegisterMessageStatusUseCase;
import com.telxira.smsportal.meta.core.usecase.SendMessageStatusUseCase;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MetaMessageStatusData;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import reactor.core.publisher.Sinks;

import java.time.Duration;

import static reactor.core.publisher.Sinks.EmitFailureHandler.busyLooping;

@Slf4j
@RequiredArgsConstructor
public class MetaMessageStatusListener {

    private final RegisterMessageStatusUseCase register;
    private final SendMessageStatusUseCase sender;
    private final ApplicationEventPublisher publisher;

    private final Sinks.Many<MetaMessageStatusData> statusSink = Sinks.many().multicast().onBackpressureBuffer();

    @Async
    @EventListener
    public void handleRegisterMessageStatusEvent(RegisterWhatsAppMessageStatusEvent event) {
        statusSink.emitNext(event.status(), busyLooping(Duration.ofSeconds(5)));
    }

    @PostConstruct
    private void consumeStatuses() {
        statusSink.asFlux()
                .subscribe(status -> {
                    log.info("Registering status {} for message {}", status.status(), status.metaMessageId());
                    register.saveStatus(status).ifPresent(
                            savedStatus -> {
                                sender.sendStatus(savedStatus.message(), status.info());
                                publisher.publishEvent(
                                        new UpdateRecentStatusOfMessageEvent(savedStatus.message())
                                );
                            }
                    );
                });
    }
}
