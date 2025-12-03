package com.telxira.smsportal.meta.inbound.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.usecase.RegisterMessageStatusUseCase;
import com.telxira.smsportal.meta.core.usecase.SendMessageStatusUseCase;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.TtlExpiredStatusData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TtlExpiredListenerTest {

    @Mock
    private RegisterMessageStatusUseCase register;

    @Mock
    private SendMessageStatusUseCase sender;

    @Mock
    private ApplicationEventPublisher publisher;

    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private TtlExpiredListener listener;

    @BeforeEach
    void setUp() {
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        listener = new TtlExpiredListener(register, sender, publisher, objectMapper);
        listener.consumeStatuses();
    }

    @Test
    void testHandleKafkaMessageStatus_shouldRegisterAndSendStatus() throws Exception {
        String jsonEvent = """
                    {
                      "trackingData": "94b4835c-cd28-49df-95d2-4abfef9b506c",
                      "status": "TTL_EXPIRED",
                      "details": "Message expired due to TTL policy.",
                      "timestamp": "2025-06-30T10:30:00Z"
                    }
                """;
        TtlExpiredStatusData statusData = objectMapper.readValue(jsonEvent, TtlExpiredStatusData.class);
        MetaMessageStatus savedStatus = new MetaMessageStatus();

        when(register.saveStatus((TtlExpiredStatusData) any())).thenReturn(Optional.of(savedStatus));

        listener.handleKafkaMessageStatus(jsonEvent);
        Thread.sleep(500);

        verify(register, times(1)).saveStatus(statusData);
    }
}
