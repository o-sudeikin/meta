package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.core.model.CloudEventType;
import io.cloudevents.CloudEvent;

import java.util.Optional;

public interface MessagingSystem {
    <T extends QueueMessage> void send(String routingKey, CloudEventType cloudEventType, T message);

    <T> Optional<T> decode(CloudEvent event, Class<T> targetClass);

    interface QueueMessage {
        String appId();
    }

}
