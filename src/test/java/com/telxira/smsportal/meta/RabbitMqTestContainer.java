package com.telxira.smsportal.meta;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.shaded.com.google.common.collect.ImmutableSet;

public final class RabbitMqTestContainer {

    private static final String RABBITMQ_IMAGE = "rabbitmq:3.11.2-management-alpine";
    private static final int PORT = 5672;
    private static final int MANAGEMENT_PORT = 15672;

    public static RabbitMQContainer createRabbitMq() {
        return new RabbitMQContainer(RABBITMQ_IMAGE)
                .withExposedPorts(PORT, MANAGEMENT_PORT)
                .withReuse(true)
                .withVhost("/whatsapp")
                .withUser("guest", "guest", ImmutableSet.of("administrator"))
                .withPermission("/", "guest", ".*", ".*", ".*")
                .withPermission("/whatsapp", "guest", ".*", ".*", ".*");
    }

    public static void registerProperties(DynamicPropertyRegistry registry, RabbitMQContainer rabbitMq) {
        registry.add("spring.rabbitmq.port", () -> rabbitMq.getMappedPort(PORT));
        registry.add("spring.rabbitmq.host", rabbitMq::getHost);
    }
}
