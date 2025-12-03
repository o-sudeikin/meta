package com.telxira.smsportal.meta.outbound.messaging.kafka;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatusEvent;
import com.telxira.smsportal.meta.expose.StatusType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.lang.reflect.Field;
import java.time.Instant;

import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("Status Event Publisher test")
class StatusEventPublisherTest {

    private static final String WHATSAPP_MESSAGE_ID = "wamid.HBgLNDg1MTAwMDYyNTAVAgASGBQzQUQzMDAyNDM2RjlCRjg3NkIxRgA=";

    private static final String WHATSAPP_MESSAGE_TRACKING_DATA = "tracking-data";

    @Mock
    private KafkaTemplate<String, String> whatsappMessageStatusTemplate;

    @InjectMocks
    private KafkaStatusEventPublisher statusEventPublisher;

    @Test
    @DisplayName("Test Successfully send to kafka")
    void testSendSuccessfully() {
        Instant now = Instant.now();

        MetaMessageStatusEvent message = new MetaMessageStatusEvent(
                ChannelType.WHATSAPP,
                WHATSAPP_MESSAGE_ID,
                WHATSAPP_MESSAGE_TRACKING_DATA,
                StatusType.FAILED,
                now);
        statusEventPublisher.send(message);
    }

    @Test
    @DisplayName("Should not send message to Kafka when KafkaTemplate not available")
    void shouldNotSendToKafkaWhenTemplateIsNotAvailalble() throws Exception {
        Field field = KafkaStatusEventPublisher.class.getDeclaredField("whatsappMessageStatusTemplate");
        field.setAccessible(true);
        field.set(statusEventPublisher, null);

        MetaMessageStatusEvent message = new MetaMessageStatusEvent(
                ChannelType.WHATSAPP,
                WHATSAPP_MESSAGE_ID,
                WHATSAPP_MESSAGE_TRACKING_DATA,
                StatusType.FAILED,
                Instant.now()
        );

        statusEventPublisher.send(message);
        verifyNoInteractions(whatsappMessageStatusTemplate);
    }
}
