package com.telxira.smsportal.meta.inbound.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.usecase.RegisterMessageStatusUseCase;
import com.telxira.smsportal.meta.core.usecase.SendMessageStatusUseCase;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.TtlExpiredStatusData;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Sinks;

import java.time.Duration;

import static com.telxira.smsportal.meta.inbound.messaging.kafka.config.KafkaConsumerConstants.STATUS_GROUP;
import static com.telxira.smsportal.meta.inbound.messaging.kafka.config.KafkaConsumerConstants.TTL_EXPIRED_TOPIC;
import static reactor.core.publisher.Sinks.EmitFailureHandler.busyLooping;

@Slf4j
@Service
@RequiredArgsConstructor
public class TtlExpiredListener {

    private final RegisterMessageStatusUseCase register;
    private final SendMessageStatusUseCase sender;
    private final ApplicationEventPublisher publisher;
    private final ObjectMapper objectMapper;

    private final Sinks.Many<TtlExpiredStatusData> statusSink = Sinks.many().multicast().onBackpressureBuffer();

    @KafkaListener(topics = TTL_EXPIRED_TOPIC, groupId = STATUS_GROUP)
    public void handleKafkaMessageStatus(String event) throws JsonProcessingException {
        TtlExpiredStatusData statusEvent = objectMapper.readValue(event, TtlExpiredStatusData.class);
        statusSink.emitNext(statusEvent, busyLooping(Duration.ofSeconds(5)));
    }

    @PostConstruct
    protected void consumeStatuses() {
        statusSink.asFlux()
                .subscribe(status -> {
                    log.info("Registering ttl expired status {} for message with tracking data {}", status.status(), status.trackingData());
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
