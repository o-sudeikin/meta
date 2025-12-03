package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.core.usecase.RegisterTemplateUseCase;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.template.management.model.WhatsAppTemplateStatusData;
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
public class WhatsAppTemplateStatusListener {

    private final RegisterTemplateUseCase templateService;

    private final Sinks.Many<WhatsAppTemplateStatusData> statusTemplateSink = Sinks.many().multicast().onBackpressureBuffer();

    @Async
    @EventListener
    public void handleRegisterMessageStatusEvent(RegisterWhatsAppTemplateStatusEvent event) {
        statusTemplateSink.emitNext(event.status(), busyLooping(Duration.ofSeconds(5)));
    }

    @PostConstruct
    private void consumeStatuses() {
        statusTemplateSink.asFlux()
                .subscribe(status -> {
                    log.info("Registering status {} for template {}", status.event(), status.messageTemplateName());
                    templateService.saveStatus(status);
                });
    }
}
