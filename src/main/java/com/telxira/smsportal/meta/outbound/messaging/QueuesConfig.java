package com.telxira.smsportal.meta.outbound.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties("whatsapp.rabbitmq")
@Data
public class QueuesConfig {

    private Map<String, QueueConfig> queues = new HashMap<>();

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class QueueConfig {
        private String name;
        private String routingKey;
        private String bind;
        private Boolean autoCreate;
    }
}
