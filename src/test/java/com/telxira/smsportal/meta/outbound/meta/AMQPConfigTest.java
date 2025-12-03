package com.telxira.smsportal.meta.outbound.meta;

import com.telxira.smsportal.meta.MinIoTestContainer;
import com.telxira.smsportal.meta.RabbitMqTestContainer;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import com.telxira.smsportal.meta.outbound.messaging.QueuesConfig;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@Testcontainers
@SpringBootTest(webEnvironment = RANDOM_PORT)
@EnableConfigurationProperties(QueuesConfig.class)
@Disabled
class AMQPConfigTest {

    @Container
    private static final RabbitMQContainer rabbitMq = RabbitMqTestContainer.createRabbitMq();

    @Container
    private static final MinIOContainer minIo = MinIoTestContainer.createMinIo();

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        RabbitMqTestContainer.registerProperties(registry, rabbitMq);
        MinIoTestContainer.registerProperties(registry, minIo);
    }

    @Autowired
    private AmqpAdmin amqpAdmin;

    @Autowired
    private QueuesConfig queuesConfig;

    @Autowired
    private AMQPConfig amqpConfig;

    @Test
    public void testQueueCreation() {
        Optional<QueuesConfig.QueueConfig> maybeConfig = queuesConfig.getQueues().values().stream().findFirst();
        assertTrue(maybeConfig.isPresent());
        assertNotNull(amqpAdmin.getQueueInfo(maybeConfig.get().getName()));
    }

    @Test
    public void testCurrentDateTimeSupplier() {
        Supplier<Instant> currentDateTimeSupplier = amqpConfig.currentDateTimeSupplier();
        assertNotNull(currentDateTimeSupplier);
        assertNotNull(currentDateTimeSupplier.get());
    }

}
