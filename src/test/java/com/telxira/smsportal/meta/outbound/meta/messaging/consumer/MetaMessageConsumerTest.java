package com.telxira.smsportal.meta.outbound.meta.messaging.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.RabbitMqTestContainer;
import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.typed.*;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.core.require.MetaMessageBuilder;
import com.telxira.smsportal.meta.core.usecase.*;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.inbound.messaging.MetaMessageConsumer;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import com.telxira.smsportal.meta.outbound.meta.TestDataProvider;
import com.telxira.smsportal.meta.outbound.meta.message.*;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.net.URI;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static com.telxira.smsportal.JacksonConfig.defaultObjectMapper;
import static com.telxira.smsportal.meta.outbound.meta.TestDataProvider.TEST_INVALID_NEW_MESSAGE_WITH_TRACKING_DATA;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@Testcontainers
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
public class MetaMessageConsumerTest {

    @Container
    private static final RabbitMQContainer rabbitMq = RabbitMqTestContainer.createRabbitMq();

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        RabbitMqTestContainer.registerProperties(registry, rabbitMq);
    }

    private final ExternalMediaMessageLinkBuilder linkBuilder = new ExternalMediaMessageLinkBuilder("https://example.com");

    private final List<MetaMessageBuilder> builders = List.of(
            new MetaTextMessageBuilder(),
            new MetaDocumentMessageBuilder(linkBuilder),
            new MetaImageMessageBuilder(linkBuilder),
            new MetaVideoMessageBuilder(linkBuilder),
            new MetaLocationMessageBuilder(),
            new MetaInteractiveMessageBuilder(new ObjectMapper())
    );

    private MetaMessageConsumer consumer;

    private String appTimeZone;

    private ObjectMapper objectMapper;

    private final ScheduleMessageUseCase messageScheduler = mock(ScheduleMessageUseCase.class);

    private final ScheduleMarkMessageAsReadUseCase statusScheduler = mock(ScheduleMarkMessageAsReadUseCase.class);

    private final ChannelMessageValidator messageValidator = mock(ChannelMessageValidator.class);

    private final SendMessageStatusUseCase statusSender = mock(SendMessageStatusUseCase.class);

    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository = mock(MetaPhoneNumberEntityRepository.class);

    private final SaveRejectedMessageUseCase saveFailedMessageUseCase = mock(SaveRejectedMessageUseCase.class);

    private Supplier<Instant> currentTimeSupplier;

    private MessagingSystem messagingSystem;

    @BeforeEach
    public void setUp() {
        objectMapper = defaultObjectMapper();
        appTimeZone = "Europe/Zurich";
        AMQPConfig amqpConfig = new AMQPConfig(null, null, appTimeZone, null, null, null, null);
        currentTimeSupplier = amqpConfig.currentDateTimeSupplier();
        messagingSystem = amqpConfig.messagingSystem(
                null,
                objectMapper, currentTimeSupplier, () -> UUID.randomUUID().toString()
        );
        MetaPhoneNumber phoneNumber = new MetaPhoneNumber().account(new MetaAccount().channel(ChannelType.WHATSAPP));
        when(phoneNumberEntityRepository.findByExternalId(any())).thenReturn(Optional.of(phoneNumber));

        AcceptMessageUseCase acceptor = new AcceptMessageUseCase(phoneNumberEntityRepository, emptyList());
        NormalizePhoneNumberUseCase normalizer = new NormalizePhoneNumberUseCase();
        consumer = new MetaMessageConsumer(messagingSystem, acceptor, messageScheduler, statusScheduler, builders, normalizer, statusSender, phoneNumberEntityRepository, List.of(messageValidator), saveFailedMessageUseCase);

        when(messageValidator.channel()).thenReturn(ChannelType.WHATSAPP);
        when(messageValidator.isValid(any())).thenReturn(ChannelMessageValidator.ValidationResult.valid());
    }

    @SneakyThrows
    @Test
    public void testProcessValidTextMessage() {
        when(messageValidator.messageType()).thenReturn(MessageType.TEXT);

        CloudEvent validCloudEvent = createValidTextCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaTextMessage.class)))
                .thenReturn(Optional.of(TestDataProvider.TEST_TEXT_INPUT_MESSAGE));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    @SneakyThrows
    @Test
    public void testProcessValidDocumentMessage() {
        when(messageValidator.messageType()).thenReturn(MessageType.DOCUMENT);

        CloudEvent validCloudEvent = createValidDocumentCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaDocumentMessage.class)))
                .thenReturn(Optional.of(TestDataProvider.TEST_DOCUMENT_INPUT_MESSAGE));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    @SneakyThrows
    @Test
    public void testProcessValidImageMessage() {
        when(messageValidator.messageType()).thenReturn(MessageType.IMAGE);

        CloudEvent validCloudEvent = createValidImageCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaImageMessage.class)))
                .thenReturn(Optional.of(TestDataProvider.TEST_IMAGE_INPUT_MESSAGE));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    @SneakyThrows
    @Test
    public void testProcessValidLocationMessage() {
        when(messageValidator.messageType()).thenReturn(MessageType.LOCATION);

        CloudEvent validCloudEvent = createValidLocationCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaLocationMessage.class)))
                .thenReturn(Optional.of(TestDataProvider.TEST_LOCATION_INPUT_MESSAGE));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    @SneakyThrows
    @Test
    public void testProcessValidButtonInteractiveMessage() {
        when(messageValidator.messageType()).thenReturn(MessageType.INTERACTIVE);

        CloudEvent validCloudEvent = createValidButtonInteractiveCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaInteractiveMessage.class)))
                .thenReturn(Optional.of(TestDataProvider.TEST_INTERACTIVE_BUTTON_INPUT_MESSAGE));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    @SneakyThrows
    @Test
    public void testProcessValidListInteractiveMessage() {
        when(messageValidator.messageType()).thenReturn(MessageType.INTERACTIVE);

        CloudEvent validCloudEvent = createValidListInteractiveCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaInteractiveMessage.class)))
                .thenReturn(Optional.of(TestDataProvider.TEST_INTERACTIVE_LIST_INPUT_MESSAGE));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    @SneakyThrows
    @Test
    public void testProcessValidVideoMessage() {
        when(messageValidator.messageType()).thenReturn(MessageType.VIDEO);

        CloudEvent validCloudEvent = createValidVideoCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaVideoMessage.class)))
                .thenReturn(Optional.of(TestDataProvider.TEST_VIDEO_INPUT_MESSAGE));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    @SneakyThrows
    @Test
    public void testProcessInvalidMessage() {
        when(messageValidator.messageType()).thenReturn(MessageType.TEXT);

        CloudEvent invalidCloudEvent = createInvalidCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any())).thenReturn(Optional.empty());

        Exception exception = assertThrows(
                AmqpRejectAndDontRequeueException.class,
                () -> consumer.processMessageToSend(invalidCloudEvent)
        );

        assertEquals("Unexpected issue while scheduling message", exception.getMessage());

        verify(statusSender, times(1)).sendStatus(any(), any());

    }

    @SneakyThrows
    @Test
    public void testProcessInvalidMessageWithTrackingData() {
        CloudEvent invalidCloudEvent = createInvalidCloudEventWithTrackingData();
        Optional<OutgoingMessageData> decoded = messagingSystem.decode(invalidCloudEvent, OutgoingMessageData.class);

        when(phoneNumberEntityRepository.findByExternalId(any())).thenReturn(Optional.empty());
        Exception exception = assertThrows(
                AmqpRejectAndDontRequeueException.class,
                () -> consumer.processMessageToSend(invalidCloudEvent)
        );

        verify(statusSender, times(1)).sendStatus(any(), any());
        verify(saveFailedMessageUseCase, times(0)).saveRejectedMessage(any(), any());

        assertEquals(TEST_INVALID_NEW_MESSAGE_WITH_TRACKING_DATA.getTrackingData(), decoded.get().getTrackingData());
        assertEquals("Phone number with ID=null not found", exception.getMessage());

    }

    @SneakyThrows
    private CloudEvent createValidTextCloudEvent() {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_TEXT_NEW_MESSAGE;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("text").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();

    }

    @SneakyThrows
    private CloudEvent createValidDocumentCloudEvent() {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_DOCUMENT_NEW_MESSAGE;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("document").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();
    }

    @SneakyThrows
    private CloudEvent createValidImageCloudEvent() {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_IMAGE_NEW_MESSAGE;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("image").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();
    }

    @SneakyThrows
    private CloudEvent createValidVideoCloudEvent() {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_VIDEO_NEW_MESSAGE;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("video").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();
    }

    @SneakyThrows
    private CloudEvent createValidLocationCloudEvent() {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_LOCATION_NEW_MESSAGE;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("location").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();
    }

    @SneakyThrows
    private CloudEvent createValidButtonInteractiveCloudEvent() {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_BUTTON_INTERACTIVE_NEW_MESSAGE;
        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("interactive").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();
    }

    @SneakyThrows
    private CloudEvent createValidListInteractiveCloudEvent() {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_LIST_INTERACTIVE_NEW_MESSAGE;
        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("interactive").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();
    }

    @SneakyThrows
    private CloudEvent createInvalidCloudEvent() {
        OutgoingMessageData testMessage = TestDataProvider.TEST_INVALID_NEW_MESSAGE;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("text").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();

    }

    @SneakyThrows
    private CloudEvent createInvalidCloudEventWithTrackingData() {
        OutgoingMessageData testMessage = TEST_INVALID_NEW_MESSAGE_WITH_TRACKING_DATA;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("text").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId(UUID.randomUUID().toString()).
                withSource(URI.create("sms-portal-whatsapp")).
                build();

    }
}
