package com.telxira.smsportal.meta.outbound.messaging.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import static com.telxira.smsportal.meta.outbound.messaging.kafka.KafkaConstants.FALLBACK_WHATSAPP_STATUS_TOPIC;

@Configuration
@ConditionalOnProperty(name = "fallback.enabled", havingValue = "true")
public class FallbackKafkaTopicConfiguration {

    @Value("${kafka.topic.partitions}")
    private Integer partitionsTopic;

    @Bean
    public NewTopic whatsappStatusTopic() {
        return TopicBuilder.name(FALLBACK_WHATSAPP_STATUS_TOPIC).partitions(partitionsTopic).build();
    }
}
