package com.telxira.smsportal.meta.outbound.meta.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.RabbitMqTestContainer;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import io.cloudevents.CloudEvent;
import io.cloudevents.jackson.JsonCloudEventData;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static com.telxira.smsportal.JacksonConfig.defaultObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

class ObjectMapperSerializationTest {

    @Container
    private static final RabbitMQContainer rabbitMq = RabbitMqTestContainer.createRabbitMq();

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        RabbitMqTestContainer.registerProperties(registry, rabbitMq);
    }

    private ObjectMapper objectMapper;
    private MessagingSystem messagingSystem;

    @BeforeEach
    public void setUp() {
        AMQPConfig amqpConfig = new AMQPConfig(null, null, "Europe/Zurich", "TestExchangeName", null, null, null);
        objectMapper = defaultObjectMapper();
        messagingSystem = amqpConfig.messagingSystem(
                null,
                objectMapper, Instant::now, () -> UUID.randomUUID().toString()
        );
    }

    @Test
    @SneakyThrows
    public void shouldSuccessfullyDeserializeCloudEvent() {
        assertDoesNotThrow(() -> {
            CloudEvent event = objectMapper.readValue(cloudEvent, CloudEvent.class);
            assertNotNull(event.getData());
            assertEquals(event.getData().getClass(), JsonCloudEventData.class);

            Optional<OutgoingMessageData> requestMessage = messagingSystem.decode(event, OutgoingMessageData.class);
            assertTrue(requestMessage.isPresent());
            assertNotNull((requestMessage.get()).getDestination());
            assertNotNull((requestMessage.get()).getPhoneNumberId());
        });
    }

    public static final String cloudEvent = """
            {
                "specversion": "1.0",
                "id": "167808ac-a385-43b2-9282-578936871696",
                "source": "sms-portal-whatsapp",
                "type": "WhatsAppMessageData",
                "datacontenttype": "application/json",
                "time": "2023-09-13T15:10:00.504+02:00",
                "data": {
                    "accountId": "167808ab-a385-43b2-9282-578936871696",
                    "destination": "48999999999",
                    "message": {
                        "type": "text",
                        "text": "Test message"
                    }
                }
            }
            """;
}
