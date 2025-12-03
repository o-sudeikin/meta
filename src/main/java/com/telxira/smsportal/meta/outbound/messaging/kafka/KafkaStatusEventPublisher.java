package com.telxira.smsportal.meta.outbound.messaging.kafka;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatusEvent;
import com.telxira.smsportal.meta.outbound.messaging.FallbackStatusEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import static com.telxira.smsportal.meta.outbound.messaging.kafka.KafkaConstants.FALLBACK_WHATSAPP_STATUS_TOPIC;

@Slf4j
@Component
@ConditionalOnProperty(name = "fallback.enabled", havingValue = "true")
@RequiredArgsConstructor
public class KafkaStatusEventPublisher implements FallbackStatusEventPublisher {
    private final KafkaTemplate<String, String> whatsappMessageStatusTemplate;
    private final MetaMessageStatusEventConverter converter;

    @Override
    public void send(MetaMessageStatusEvent message) {
        try {
            String messageJson = converter.toJson(message);
            whatsappMessageStatusTemplate.send(FALLBACK_WHATSAPP_STATUS_TOPIC, messageJson);
        } catch (Exception e) {
            log.info("KafkaTemplate is not available, skipping Kafka send, reason: {}", e.getMessage());
        }
    }
}
