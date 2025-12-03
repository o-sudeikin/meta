package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatusEvent;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.expose.StatusInfo;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.messaging.kafka.KafkaStatusEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.stream.Stream;

import static com.telxira.smsportal.meta.expose.StatusType.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Send Message Status Test")
class SendMessageStatusUseCaseTest {

    private static final String WHATSAPP_MESSAGE_ID = "wamid.HBgLNDg1MTAwMDYyNTAVAgASGBQzQUQzMDAyNDM2RjlCRjg3NkIxRgA=";
    private static final String WHATSAPP_MESSAGE_TEXT = "test message text";
    private static final String WHATSAPP_MESSAGE_TRACKING_DATA = "tracking-data";

    @Mock
    private MessagingSystem messagingSystem;

    @Mock
    private KafkaStatusEventPublisher kafkaPublisher;

    private String getStatusQueueRoutingKey;

    private SendMessageStatusUseCase sendMessageStatusUseCase;


    @BeforeEach
    void setUp() {
        getStatusQueueRoutingKey = "some.value";
        sendMessageStatusUseCase = Mockito.spy(new SendMessageStatusUseCase(
                messagingSystem, getStatusQueueRoutingKey, kafkaPublisher));
    }

    @ParameterizedTest
    @EnumSource(value = StatusType.class, names = "TTL_EXPIRED", mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("Test send all statuses messages to Kafka with trackingData")
    void testSendAllStatusesMessageToKafka(StatusType statusType) {
        MetaMessageStatusEvent statusEvent = new MetaMessageStatusEvent(ChannelType.WHATSAPP,
                WHATSAPP_MESSAGE_ID,
                WHATSAPP_MESSAGE_TRACKING_DATA,
                statusType,
                Instant.now());

        doReturn(statusEvent)
                .when(sendMessageStatusUseCase)
                .buildStatusEvent(any(MetaMessage.class), any(StatusInfo.class));

        MetaMessage expectedTextMessage = createMetaMessage();

        sendMessageStatusUseCase.sendStatus(expectedTextMessage, StatusInfo.builder().status(statusType).build());
        verify(kafkaPublisher, times(1))
                .send(any(MetaMessageStatusEvent.class));
    }


    @Test
    @DisplayName("Test not send status with trackingData is null")
    void testNotSendMessageWithoutTrackingData() {
        MetaMessage expectedTextMessage = createMetaMessage();
        expectedTextMessage.trackingData(null);

        sendMessageStatusUseCase.sendStatus(expectedTextMessage, StatusInfo.builder().status(DELIVERED).build());
        verifyNoInteractions(kafkaPublisher);
    }

    @ParameterizedTest
    @MethodSource("provideEventsWithNullFields")
    @DisplayName("Test sendStatus sends event even with null fields")
    void testSendStatusWithNullFields(MetaMessageStatusEvent statusEvent) {
        doReturn(statusEvent)
                .when(sendMessageStatusUseCase)
                .buildStatusEvent(any(MetaMessage.class), any(StatusInfo.class));

        MetaMessage metaMessage = createMetaMessage();

        sendMessageStatusUseCase.sendStatus(metaMessage, StatusInfo.builder().status(statusEvent.status()).build());

        verify(kafkaPublisher, times(1)).send(statusEvent);

        reset(kafkaPublisher);
    }

    static Stream<Arguments> provideEventsWithNullFields() {
        return Stream.of(
                Arguments.of(new MetaMessageStatusEvent(ChannelType.WHATSAPP, null, WHATSAPP_MESSAGE_TRACKING_DATA, REJECTED, Instant.now())),
                Arguments.of(new MetaMessageStatusEvent(ChannelType.WHATSAPP, WHATSAPP_MESSAGE_ID, WHATSAPP_MESSAGE_TRACKING_DATA, StatusType.DELIVERED, Instant.now())),
                Arguments.of(new MetaMessageStatusEvent(null, WHATSAPP_MESSAGE_ID, WHATSAPP_MESSAGE_TRACKING_DATA, StatusType.DELIVERED, Instant.now())),
                Arguments.of(new MetaMessageStatusEvent(null, null, WHATSAPP_MESSAGE_TRACKING_DATA, null, null))
        );
    }


    private MetaMessage createMetaMessage() {
        MetaMessage expectedTextMessage = new MetaTextMessage(WHATSAPP_MESSAGE_TEXT);
        expectedTextMessage.id(1L);
        expectedTextMessage.metaMessageId(WHATSAPP_MESSAGE_ID);
        expectedTextMessage.recentStatus(StatusType.NEW);
        expectedTextMessage.campaignId(1L); // set campaign id to skip other functionality
        expectedTextMessage.trackingData(WHATSAPP_MESSAGE_TRACKING_DATA);
        return expectedTextMessage;
    }
}
