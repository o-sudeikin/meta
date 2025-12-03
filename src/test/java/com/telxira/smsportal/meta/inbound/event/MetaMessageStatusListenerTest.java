package com.telxira.smsportal.meta.inbound.event;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.usecase.RegisterMessageStatusUseCase;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MetaMessageStatusData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;

import java.time.Instant;

import static com.telxira.smsportal.meta.expose.StatusType.READ;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@Import(MockedRabbitMqConfig.class)
class MetaMessageStatusListenerTest {

    @Autowired
    private ApplicationEventPublisher publisher;

    @MockBean
    private RegisterMessageStatusUseCase register;

    @Test
    public void shouldHandleRegisterWhatsAppMessageStatusEvent() {
        // given
        var event = new RegisterWhatsAppMessageStatusEvent(
                MetaMessageStatusData.builder()
                        .metaMessageId("whats app message id")
                        .status(READ)
                        .timestamp(Instant.now())
                        .build()
        );

        // when
        publisher.publishEvent(event);

        // then
        verify(register, timeout(1000).times(1)).saveStatus(event.status());
    }
}
