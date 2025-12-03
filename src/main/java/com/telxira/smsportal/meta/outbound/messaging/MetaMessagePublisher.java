package com.telxira.smsportal.meta.outbound.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.core.model.CloudEventType;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.outbound.exception.MetaGeneralException;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import io.cloudevents.core.data.PojoCloudEventData;
import io.cloudevents.jackson.JsonFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.net.URI;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Supplier;

import static io.cloudevents.jackson.PojoCloudEventDataMapper.from;

@Slf4j
@RequiredArgsConstructor
public class MetaMessagePublisher implements MessagingSystem {

    private final AmqpTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final Supplier<Instant> currentTimeSupplier;
    private final Supplier<String> messageIdSupplier;
    private final String exchangeName;
    private final ZoneOffset appZoneOffset;

    public <T extends QueueMessage> void send(String routingKey, CloudEventType cloudEventType, T message) {
        CloudEvent cloudEvent = getCloudEvent(message, cloudEventType);
        if (cloudEvent != null) {
            try {
                Message messageToSend = MessageBuilder.withBody(objectMapper.writeValueAsBytes(cloudEvent))
                        .setContentType(JsonFormat.CONTENT_TYPE)
                        .setHeader("appId", message.appId())
                        .build();

                rabbitTemplate.convertAndSend(exchangeName, routingKey, messageToSend);
            } catch (AmqpException | JsonProcessingException amqpEx) {
                log.error("Cannot send message to {} with routingKey {}", exchangeName, routingKey, amqpEx);

                throw new MetaGeneralException("Error sending message", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }
    }

    protected <T> CloudEvent getCloudEvent(T message, CloudEventType cloudEventType) {
        try {
            return CloudEventBuilder.v1()
                    .withType(cloudEventType.getType())
                    .withData(objectMapper.writeValueAsBytes(message))
                    .withTime(currentTimeSupplier.get().atOffset(appZoneOffset))
                    .withDataContentType(MediaType.APPLICATION_JSON_VALUE)
                    .withId(messageIdSupplier.get())
                    .withSource(URI.create("sms-portal-whatsapp"))
                    .build();
        } catch (JsonProcessingException e) {
            log.error("Cannot serialize message {} to send via RabbitMQ", message, e);
        }
        return null;
    }

    @Override
    public <T> Optional<T> decode(CloudEvent event, Class<T> targetClass) {
        var mapper = from(objectMapper, targetClass);
        return Optional.ofNullable(event)
                .map(CloudEvent::getData)
                .map(mapper::map)
                .map(PojoCloudEventData::getValue);
    }

}
