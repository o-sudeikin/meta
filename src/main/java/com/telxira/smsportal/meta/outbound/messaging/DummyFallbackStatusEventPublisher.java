package com.telxira.smsportal.meta.outbound.messaging;

import com.telxira.smsportal.meta.core.model.message.MetaMessageStatusEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "fallback.enabled", havingValue = "false")
public class DummyFallbackStatusEventPublisher implements FallbackStatusEventPublisher {
    @Override
    public void send(MetaMessageStatusEvent message) {
        log.info("Simulate sending status for fallback check, trackingData: {}", message.trackingData());
    }
}

