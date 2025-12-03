package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.model.message.typed.MetaMediaMessage;
import com.telxira.smsportal.meta.outbound.fileservice.FileService;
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
public class DeleteMediaFromStorageListener {

    private final FileService fileService;

    private final Sinks.Many<MetaMediaMessage> messageSink = Sinks.many().multicast().onBackpressureBuffer();

    @Async
    @EventListener
    public void handleDeleteMediaFromStorageEvent(DeleteMediaFromStorageEvent event) {
        messageSink.emitNext(event.message(), busyLooping(Duration.ofSeconds(5)));
    }

    @PostConstruct
    private void consumeMessages() {
        messageSink.asFlux()
                .subscribe(
                        message -> fileService.deleteFile(message.metaMessageId()).subscribe(
                                deleted -> {
                                    if (deleted) {
                                        log.info("Media for message {} deleted", message.externalId());
                                    }
                                }
                        )
                );
    }
}
