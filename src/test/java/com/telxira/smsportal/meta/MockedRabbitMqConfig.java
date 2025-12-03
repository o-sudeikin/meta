package com.telxira.smsportal.meta;

import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;

@TestConfiguration
public class MockedRabbitMqConfig {

    @MockBean
    AMQPConfig amqpConfig;

    @MockBean
    MessagingSystem messagingSystem;
}
