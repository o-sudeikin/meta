package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.usecase.UpdateRecentStatusUseCase;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import reactor.core.publisher.Sinks;

import java.time.Duration;

import static reactor.core.publisher.Sinks.EmitFailureHandler.busyLooping;

@Slf4j
@RequiredArgsConstructor
public class MetaMessageRecentStatusListener {

    private final UpdateRecentStatusUseCase updater;

    private final Sinks.Many<MetaMessage> messageSink = Sinks.many().multicast().onBackpressureBuffer();

    @Async
    @EventListener
    public void handleIncomingMessageEvent(UpdateRecentStatusOfMessageEvent event) {
        messageSink.emitNext(event.message(), busyLooping(Duration.ofSeconds(5)));
    }

    @PostConstruct
    private void consumeEvents() {
        messageSink.asFlux()
                .subscribe(updater::updateRecentStatus);
    }
}
