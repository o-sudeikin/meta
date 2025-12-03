package com.telxira.smsportal.meta.outbound.messaging.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatusEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MetaMessageStatusEventConverter {
    private final ObjectMapper objectMapper;

    public String toJson(MetaMessageStatusEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new RuntimeException("Could not convert MetaMessageStatusEvent to JSON", e);
        }
    }
}
