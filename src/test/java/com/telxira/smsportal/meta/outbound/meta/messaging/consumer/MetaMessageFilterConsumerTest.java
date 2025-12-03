package com.telxira.smsportal.meta.outbound.meta.messaging.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.telxira.smsportal.meta.RabbitMqTestContainer;
import com.telxira.smsportal.meta.core.model.DestinationFilteringMode;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.*;
import com.telxira.smsportal.meta.core.usecase.*;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.inbound.messaging.MetaMessageConsumer;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import com.telxira.smsportal.meta.outbound.meta.TestDataProvider;
import com.telxira.smsportal.meta.outbound.meta.message.*;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static com.telxira.smsportal.JacksonConfig.defaultObjectMapper;
import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.outbound.meta.TestDataProvider.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@Testcontainers
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class MetaMessageFilterConsumerTest {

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

    private final MetaPhoneNumberEntityRepository phoneNumberEntityRepository = mock(MetaPhoneNumberEntityRepository.class);

    @Mock
    private final ChannelMessageValidator messageValidator = mock(ChannelMessageValidator.class);

    private MetaMessageConsumer consumer;

    private String appTimeZone;

    private ObjectMapper objectMapper;

    private final ScheduleMessageUseCase messageScheduler = mock(ScheduleMessageUseCase.class);

    private final ScheduleMarkMessageAsReadUseCase statusScheduler = mock(ScheduleMarkMessageAsReadUseCase.class);

    private final SendMessageStatusUseCase statusSender = mock(SendMessageStatusUseCase.class);

    private final SaveRejectedMessageUseCase saveFailedMessageUseCase = mock(SaveRejectedMessageUseCase.class);

    private Supplier<Instant> currentTimeSupplier;

    @BeforeEach
    public void setUp() {
        objectMapper = defaultObjectMapper();
        appTimeZone = "Europe/Zurich";
        AMQPConfig amqpConfig = new AMQPConfig(null, null, appTimeZone, null, null, null, null);
        currentTimeSupplier = amqpConfig.currentDateTimeSupplier();
        MessagingSystem messagingSystem = amqpConfig.messagingSystem(
                null,
                objectMapper, currentTimeSupplier, () -> UUID.randomUUID().toString()
        );
        MetaDestinationFilterRepository destinationFilterRepository = mock(MetaDestinationFilterRepository.class);
        when(destinationFilterRepository.doesDestinationExist(1L, "+48999999999", DestinationFilteringMode.BLACKLIST))
                .thenReturn(Boolean.TRUE);
        when(destinationFilterRepository.doesDestinationExist(2L, "+48999999999", DestinationFilteringMode.WHITELIST))
                .thenReturn(Boolean.TRUE);
        when(destinationFilterRepository.doesDestinationExist(3L, "+48999999999", DestinationFilteringMode.BLACKLIST))
                .thenReturn(Boolean.FALSE);
        when(destinationFilterRepository.doesDestinationExist(3L, "+48999999999", DestinationFilteringMode.WHITELIST))
                .thenReturn(Boolean.FALSE);

        List<AcceptMessageUseCase.MessageChecker> checkers = List.of(
                new DestinationFilteringCheckUseCase(destinationFilterRepository)
        );

        MetaAccountRepository accountRepository = mock(MetaAccountRepository.class);
        MetaAccount account1 = new MetaAccount().id(1L).channel(WHATSAPP).filteringMode(DestinationFilteringMode.BLACKLIST);
        when(accountRepository.findByBusinessAccountId("10000000-0000-0000-0000-000000000000"))
                .thenReturn(Optional.of(account1));
        MetaAccount account2 = new MetaAccount().id(2L).channel(WHATSAPP).filteringMode(DestinationFilteringMode.WHITELIST);
        when(accountRepository.findByBusinessAccountId("20000000-0000-0000-0000-000000000000"))
                .thenReturn(Optional.of(account2));
        MetaAccount account3 = new MetaAccount().id(3L).channel(WHATSAPP).filteringMode(DestinationFilteringMode.DEFAULT);
        when(accountRepository.findByBusinessAccountId("30000000-0000-0000-0000-000000000000"))
                .thenReturn(Optional.of(account3));

        MetaPhoneNumberEntityRepository phoneNumberEntityRepository = mock(MetaPhoneNumberEntityRepository.class);
        when(phoneNumberEntityRepository.findByExternalId(UUID.fromString("10000000-0000-0000-0000-000000000000")))
                .thenReturn(Optional.of(new MetaPhoneNumber().id(1L).account(account1)));
        when(phoneNumberEntityRepository.findByExternalId(UUID.fromString("20000000-0000-0000-0000-000000000000")))
                .thenReturn(Optional.of(new MetaPhoneNumber().id(2L).account(account2)));
        when(phoneNumberEntityRepository.findByExternalId(UUID.fromString("30000000-0000-0000-0000-000000000000")))
                .thenReturn(Optional.of(new MetaPhoneNumber().id(3L).account(account3)));

        AcceptMessageUseCase acceptor = new AcceptMessageUseCase(phoneNumberEntityRepository, checkers);
        NormalizePhoneNumberUseCase normalizer = new NormalizePhoneNumberUseCase();
        consumer = new MetaMessageConsumer(
                messagingSystem, acceptor, messageScheduler, statusScheduler,
                builders, normalizer, statusSender, phoneNumberEntityRepository, List.of(messageValidator),
                saveFailedMessageUseCase
        );

        when(messageValidator.channel()).thenReturn(WHATSAPP);
        when(messageValidator.messageType()).thenReturn(MessageType.TEXT);
        when(messageValidator.isValid(any())).thenReturn(ChannelMessageValidator.ValidationResult.valid());
    }

    @Test
    public void testProcessValidTextMessageWithNumberOnBlackList() throws IOException {
        CloudEvent validCloudEvent = createValidTextForBlackListTestCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaTextMessage.class)))
                .thenReturn(Optional.of(TEST_TEXT_INPUT_MESSAGE_WITH_NUMBER_ON_BLACK_LIST));

        Exception exception = assertThrows(
                AmqpRejectAndDontRequeueException.class,
                () -> consumer.processMessageToSend(validCloudEvent)
        );

        assertEquals("Destination +48999999999 is blacklisted", exception.getMessage());

        verify(statusSender, times(1)).sendStatus(any(), any());
    }

    @Test
    public void testProcessValidTextMessageWithNumberOnWhiteList() throws IOException {
        CloudEvent validCloudEvent = createValidTextForWhiteListTestCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaTextMessage.class)))
                .thenReturn(Optional.of(TEST_TEXT_INPUT_MESSAGE_WITH_NUMBER_ON_WHITE_LIST));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    @Test
    public void testProcessValidTextMessageWithNumberNotOnBlackListOrWhiteList() throws IOException {
        CloudEvent validCloudEvent = createValidTextWithoutFilteringFromListTestCloudEvent();

        when(messageScheduler.schedule(any(MetaPhoneNumber.class), any(MetaTextMessage.class)))
                .thenReturn(Optional.of(TEST_TEXT_INPUT_MESSAGE_WITH_ACCOUNT_WITHOUT_FILTERING_LIST));

        consumer.processMessageToSend(validCloudEvent);

        verify(statusSender, never()).sendStatus(any(), any());
    }

    private CloudEvent createValidTextForBlackListTestCloudEvent() throws JsonProcessingException {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_TEXT_INPUT_MESSAGE_WITH_NUMBER_ON_BLACK_LIST;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("text").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId("10000000-0000-0000-0000-000000000000").
                withSource(URI.create("sms-portal-whatsapp")).
                build();

    }


    private CloudEvent createValidTextForWhiteListTestCloudEvent() throws JsonProcessingException {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_TEXT_INPUT_MESSAGE_WITH_NUMBER_ON_WHITE_LIST;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("text").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId("20000000-0000-0000-0000-000000000000").
                withSource(URI.create("sms-portal-whatsapp")).
                build();

    }

    private CloudEvent createValidTextWithoutFilteringFromListTestCloudEvent() throws JsonProcessingException {
        OutgoingMessageData testMessage = TestDataProvider.TEST_VALID_TEXT_INPUT_MESSAGE_WITH_ACCOUNT_WITHOUT_FILTERING_LIST_MODE;

        ZoneOffset offset = ZoneId.of(appTimeZone).getRules().getOffset(currentTimeSupplier.get());

        return CloudEventBuilder.v1().
                withType("text").
                withData(objectMapper.writeValueAsBytes(testMessage)).
                withTime(Instant.now().atOffset(offset)).
                withDataContentType(MediaType.APPLICATION_JSON_VALUE).
                withId("30000000-0000-0000-0000-000000000000").
                withSource(URI.create("sms-portal-whatsapp")).
                build();

    }


}
