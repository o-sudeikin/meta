package com.telxira.smsportal.meta.inbound.messaging.kafka.config;

import lombok.experimental.UtilityClass;

@UtilityClass
public class KafkaConsumerConstants {
    public static final String TTL_EXPIRED_TOPIC = "fallback.ttl-expired.whatsapp";

    public static final String STATUS_GROUP = "statusGroup";
}
