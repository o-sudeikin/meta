package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.outbound.meta.messenger.model.WatermarkBasedMessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.MetaMessageStatusData;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.model.TtlExpiredStatusData;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusType.*;
import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
@DirtiesContext
public class RegisterMessageStatusUseCaseTest {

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

    @Autowired
    private RegisterMessageStatusUseCase registerMessageStatusUseCase;

    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    private UUID phoneExternalId;

    @AfterEach
    void tearDown() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    void shouldMarkMessageAsDelivered() {
        //given
        ChannelType channel = ChannelType.WHATSAPP;
        MetaTenant tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(createMetaAccount(tenant, channel));
        var phoneNumber = metaPhoneNumberEntityRepository.save(createPhoneNumber(account));
        var target = targetRepository.save(createMetaTarget(phoneNumber));

        messageRepository.save(
                MetaTextMessage.builder()
                        .target(target)
                        .text("test")
                        .externalId(randomUUID())
                        .metaMessageId("test.id.1")
                        .recentStatus(NEW)
                        .direction(OUTGOING)
                        .build());
        var statusData = MetaMessageStatusData.builder()
                .metaMessageId("test.id.1")
                .status(DELIVERED)
                .timestamp(Instant.now())
                .build();

        //when
        Optional<MetaMessageStatus> status = registerMessageStatusUseCase.saveStatus(statusData);

        //then
        assertTrue(status.isPresent());
        assertTrue(statusRepository.findById(status.get().id()).isPresent());
        assertEquals(DELIVERED, statusRepository.findById(status.get().id()).get().messageStatus());
    }

    @Test
    void shouldMarkMessageAsRead() {
        //given
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(ChannelType.MESSENGER)
                        .businessAccountId("ba.id346")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        phoneExternalId = randomUUID();
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(phoneExternalId)
                        .source("31425923456")
                        .account(account)
                        .name("fake")
                        .phoneNumber("fake")
        );
        var target = targetRepository.save(
                new MetaTarget()
                        .phoneNumber(phoneNumber)
                        .externalId(randomUUID())
                        .metaDestination(new MetaDestination()
                                .destination("2213")
                                .countryCode(48)));
        var message1 = messageRepository.save(
                MetaTextMessage.builder()
                        .target(target)
                        .text("test")
                        .externalId(randomUUID())
                        .metaMessageId("test.id.1")
                        .recentStatus(NEW)
                        .direction(OUTGOING)
                        .build());

        var message2 = messageRepository.save(
                MetaTextMessage.builder()
                        .target(target)
                        .text("test")
                        .externalId(randomUUID())
                        .metaMessageId("test.id.2")
                        .recentStatus(DELIVERED)
                        .direction(OUTGOING)
                        .build());
        statusRepository.save(
                new MetaMessageStatus()
                        .message(message1)
                        .messageStatus(NEW)
                        .statusTimestamp(Instant.now())
        );
        statusRepository.save(
                new MetaMessageStatus()
                        .message(message2)
                        .messageStatus(DELIVERED)
                        .statusTimestamp(Instant.now())
        );
        //when
        var statusData = WatermarkBasedMessageStatusData.builder()
                .status(READ)
                .senderId("31425923456")
                .watermark(Instant.now())
                .recipientId("2213")
                .build();

        List<MetaMessageStatus> metaMessageStatuses = registerMessageStatusUseCase.saveStatus(statusData);

        //then
        assertFalse(metaMessageStatuses.isEmpty());
        assertEquals(READ, statusRepository.findById(metaMessageStatuses.get(0).id()).get().messageStatus());
        assertEquals(READ, statusRepository.findById(metaMessageStatuses.get(1).id()).get().messageStatus());
    }

    @Test
    void testShouldMarkMessageAsTtlExpired() {
        //given
        ChannelType channel = ChannelType.WHATSAPP;
        MetaTenant tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(createMetaAccount(tenant, channel));
        var phoneNumber = metaPhoneNumberEntityRepository.save(createPhoneNumber(account));
        var target = targetRepository.save(createMetaTarget(phoneNumber));

        messageRepository.save(
                MetaTextMessage.builder()
                        .target(target)
                        .text("test")
                        .externalId(randomUUID())
                        .metaMessageId("test.id.1")
                        .trackingData("trackingData")
                        .recentStatus(NEW)
                        .direction(OUTGOING)
                        .build());

        TtlExpiredStatusData ttlExpiredStatusdata = new TtlExpiredStatusData("trackingData", TTL_EXPIRED, "TestDetails", Instant.now());

        //when
        Optional<MetaMessageStatus> status = registerMessageStatusUseCase.saveStatus(ttlExpiredStatusdata);

        //then
        assertTrue(status.isPresent());
        assertTrue(statusRepository.findById(status.get().id()).isPresent());
        assertEquals(TTL_EXPIRED, statusRepository.findById(status.get().id()).get().messageStatus());
    }

    @Test
    void testShouldNotUpdateIfAlreadyTtlExpired() {
        // given
        ChannelType channel = ChannelType.WHATSAPP;
        MetaTenant tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(createMetaAccount(tenant, channel));
        var phoneNumber = metaPhoneNumberEntityRepository.save(createPhoneNumber(account));
        var target = targetRepository.save(createMetaTarget(phoneNumber));

        messageRepository.save(
                MetaTextMessage.builder()
                        .target(target)
                        .text("expired message")
                        .externalId(randomUUID())
                        .metaMessageId("test.id.2")
                        .trackingData("expiredTrackingData")
                        .recentStatus(TTL_EXPIRED)
                        .direction(OUTGOING)
                        .build());

        TtlExpiredStatusData ttlExpiredStatusdata = new TtlExpiredStatusData(
                "expiredTrackingData",
                TTL_EXPIRED,
                "Already expired",
                Instant.now()
        );

        // when
        Optional<MetaMessageStatus> result = registerMessageStatusUseCase.saveStatus(ttlExpiredStatusdata);

        // then
        assertTrue(result.isEmpty(), "Status should not be saved again if already TTL_EXPIRED");
        assertEquals(0, statusRepository.count(), "No new status should be created");
    }

    @Test
    void shouldMarkMessageAsErrorWithDetails() {
        //given
        ChannelType channel = ChannelType.MESSENGER;
        MetaTenant tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(createMetaAccount(tenant, channel));
        var phoneNumber = metaPhoneNumberEntityRepository.save(createPhoneNumber(account));
        var target = targetRepository.save(createMetaTarget(phoneNumber));

        var message = messageRepository.save(
                MetaTextMessage.builder()
                        .target(target)
                        .text("test")
                        .externalId(randomUUID())
                        .metaMessageId("test.id.1")
                        .recentStatus(NEW)
                        .direction(OUTGOING)
                        .build());

        statusRepository.save(
                new MetaMessageStatus()
                        .message(message)
                        .messageStatus(NEW)
                        .statusTimestamp(Instant.now())
        );

        //when
        var statusData = MetaMessageStatusData.builder()
                .metaMessageId(message.metaMessageId())
                .timestamp(Instant.now())
                .status(FAILED)
                .details("Failed details")
                .build();

        Optional<MetaMessageStatus> metaMessageStatusOp = registerMessageStatusUseCase.saveStatus(statusData);

        //then
        assertTrue(metaMessageStatusOp.isPresent());
        MetaMessageStatus metaMessageStatus = statusRepository.findById(metaMessageStatusOp.get().id()).get();
        assertEquals(FAILED, metaMessageStatus.messageStatus());
        assertEquals("Failed details", metaMessageStatus.details());
    }


    @Test
    void shouldMarkMessageAsDeliveredUsingOlMessengerWay() {
        //given
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(ChannelType.MESSENGER)
                        .businessAccountId("ba.id348")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(randomUUID())
                        .source("31425923245")
                        .account(account)
                        .name("fake")
                        .phoneNumber("fake")
        );
        var target = targetRepository.save(
                new MetaTarget()
                        .phoneNumber(phoneNumber)
                        .externalId(randomUUID())
                        .metaDestination(new MetaDestination()
                                .destination("2213")
                                .countryCode(48)));
        var message = messageRepository.save(
                MetaTextMessage.builder()
                        .target(target)
                        .text("test")
                        .externalId(randomUUID())
                        .metaMessageId("test.id.1")
                        .recentStatus(NEW)
                        .direction(OUTGOING)
                        .build());
        statusRepository.save(
                new MetaMessageStatus()
                        .message(message)
                        .messageStatus(NEW)
                        .statusTimestamp(Instant.now().minus(1, ChronoUnit.MINUTES))
                        .details("test"));
        //when
        var statusData = WatermarkBasedMessageStatusData.builder()
                .status(DELIVERED)
                .senderId("31425923245")
                .watermark(Instant.now())
                .recipientId("2213")
                .build();

        List<MetaMessageStatus> statuses = registerMessageStatusUseCase.saveStatus(statusData);

        //then
        assertFalse(statuses.isEmpty());
        assertTrue(statusRepository.findById(statuses.get(0).id()).isPresent());
        assertEquals(DELIVERED, statusRepository.findById(statuses.get(0).id()).get().messageStatus());
    }

    private MetaAccount createMetaAccount(MetaTenant tenant, ChannelType channel) {
        return new MetaAccount()
                .tenant(tenant)
                .channel(channel)
                .businessAccountId("ba.id349")
                .accessToken("TheAcCeSsToKen")
                .metaAppId("123321")
                .externalId(randomUUID())
                .webhookVerifyToken("the_token")
                .appId("appId");
    }

    private MetaPhoneNumber createPhoneNumber(MetaAccount account) {
        return new MetaPhoneNumber()
                .account(account)
                .externalId(UUID.randomUUID())
                .source("31425921234")
                .name("fake")
                .phoneNumber("fake");
    }

    private MetaTarget createMetaTarget(MetaPhoneNumber phoneNumber) {
        return new MetaTarget()
                .phoneNumber(phoneNumber)
                .externalId(randomUUID())
                .metaDestination(new MetaDestination()
                        .destination("2213")
                        .countryCode(48));
    }
}
