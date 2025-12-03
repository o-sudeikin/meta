package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.expose.IncomingMessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.messenger.MessengerRestClient;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerAndInstagramMessageBody;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.MessengerMessageResponse;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static com.telxira.smsportal.meta.core.model.ChannelType.MESSENGER;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.expose.StatusType.DELIVERED;
import static com.telxira.smsportal.meta.expose.StatusType.READ;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
@DirtiesContext
class MessengerMarkMessageAsReadUseCaseTest {

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private MetaMessageStatusEntityRepository statusRepository;

    @MockBean
    private MessengerRestClient messengerRestClient;

    @Autowired
    private ScheduleMarkMessageAsReadUseCase scheduleMarkMessageAsReadUseCase;

    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    private static final UUID tenantExternalId = randomUUID();
    private static UUID messageExternalId;
    private static UUID accountExternalId;
    private static UUID phoneNumberExternalId;

    @BeforeEach
    void setUp() {
        statusRepository.deleteAll();
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();

        messageExternalId = randomUUID();
        accountExternalId = randomUUID();
        phoneNumberExternalId = randomUUID();

        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(tenantExternalId)
        );

        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(MESSENGER)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .filteringMode(DestinationFilteringMode.DEFAULT)
                        .externalId(accountExternalId)
                        .metaAppId("123321")
                        .appId("appid")
                        .webhookVerifyToken("the_token")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(phoneNumberExternalId)
                        .source(UUID.randomUUID().toString())
                        .account(account)
                        .name("fake")
                        .phoneNumber("fake")
        );

        var target = targetRepository.save(
                new MetaTarget()
                        .externalId(randomUUID())
                        .phoneNumber(phoneNumber)
                        .metaDestination(
                                new MetaDestination()
                                        .destination("1111188777666")
                        )
        );

        messageRepository.save(
                new MetaTextMessage("message content")
                        .externalId(messageExternalId)
                        .metaMessageId("wa.id")
                        .target(target)
                        .direction(INCOMING)
                        .recentStatus(DELIVERED)
        );
    }

    @AfterEach
    void tearDown() {
        statusRepository.deleteAll();
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    public void shouldMarkMessageAsRead() {
        // given
        var input = IncomingMessageStatusData.builder()
                .messageId(messageExternalId)
                .accountId(accountExternalId)
                .status(READ)
                .build();
        when(messengerRestClient.sendMessage(eq("31425922134"), eq("Bearer TheAcCeSsToKen"), eq("TheAcCeSsToKen"), any(MessengerAndInstagramMessageBody.class)))
                .thenReturn(Mono.just(
                        MessengerMessageResponse.builder()
                                .recipientId("ba.id")
                                .messageId("msg-1")
                                .build()
                ));

        // when
        var scheduledStatus = scheduleMarkMessageAsReadUseCase.schedule(input);

        // then
        assertTrue(scheduledStatus.isPresent());

        var status = scheduledStatus.get();
        assertEquals(READ, status.messageStatus());
        assertNull(status.statusTimestamp());

        AtomicReference<Optional<MetaMessageStatus>> foundStatusRef = new AtomicReference<>();
        await().atMost(1, SECONDS).until(() -> {
            foundStatusRef.set(statusRepository.findById(status.id()));
            return foundStatusRef.get().isPresent();
        });

        var foundStatus = foundStatusRef.get().get();
        assertEquals(status.message().id(), foundStatus.message().id());
        assertEquals(READ, foundStatus.messageStatus());
    }

    @Test
    public void shouldNotMarkMessageAsReadWithDifferentExternalId() {
        // given
        var differentAccountExternalId = randomUUID();

        var input = IncomingMessageStatusData.builder()
                .messageId(messageExternalId)
                .accountId(differentAccountExternalId)
                .status(READ)
                .build();

        // when
        var scheduledStatus = scheduleMarkMessageAsReadUseCase.schedule(input);

        // then
        assertFalse(scheduledStatus.isPresent());
    }

    @Test
    public void shouldNotMarkMessageAsReadWithDifferentMessageId() {
        // given
        var input = IncomingMessageStatusData.builder()
                .messageId(UUID.randomUUID())
                .accountId(accountExternalId)
                .status(READ)
                .build();

        // when
        var scheduledStatus = scheduleMarkMessageAsReadUseCase.schedule(input);

        // then
        assertFalse(scheduledStatus.isPresent());
    }
}
