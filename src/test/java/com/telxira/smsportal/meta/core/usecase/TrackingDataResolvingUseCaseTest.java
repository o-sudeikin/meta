package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.expose.StatusType.PREPARED;
import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class TrackingDataResolvingUseCaseTest {

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private TrackingDataResolvingUseCase trackingDataResolver;

    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @AfterEach
    void tearDown() {
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    public void shouldNotReturnTrackingDataIfThereIsNoContext() {
        // given
        var tenant = saveTenant();
        var account = saveAccount(tenant);
        var phoneNumber = savePhoneNumber(account);
        var target = saveTarget(phoneNumber);

        var messageWithoutContext = messageRepository.save(
                prepareMessage(target)
                        .metaMessageContextId(null)
        );

        // when
        String trackingData = trackingDataResolver.resolveTrackingData(messageWithoutContext);

        // then
        assertNull(trackingData);
    }

    @Test
    public void shouldNotReturnTrackingDataIfThereIsContextWhichIsMissing() {
        // given
        var tenant = saveTenant();
        var account = saveAccount(tenant);
        var phoneNumber = savePhoneNumber(account);
        var target = saveTarget(phoneNumber);

        var messageWithContext = messageRepository.save(
                prepareMessage(target)
                        .metaMessageContextId("wa.12345")
        );

        // when
        String trackingData = trackingDataResolver.resolveTrackingData(messageWithContext);

        // then
        assertNull(trackingData);
    }

    @Test
    public void shouldNotReturnTrackingDataIfThereIsContextButThereIsNoTrackingDataInTheContext() {
        // given
        var tenant = saveTenant();
        var account = saveAccount(tenant);
        var phoneNumber = savePhoneNumber(account);
        var target = saveTarget(phoneNumber);

        messageRepository.save(
                prepareMessage(target)
                        .metaMessageId("wa.12345")
                        .trackingData(null)
        );

        var messageWithContext = messageRepository.save(
                prepareMessage(target)
                        .metaMessageContextId("wa.12345")
        );

        // when
        String trackingData = trackingDataResolver.resolveTrackingData(messageWithContext);

        // then
        assertNull(trackingData);
    }

    @Test
    public void shouldReturnTrackingDataIfThereIsContextWithTrackingData() {
        // given
        var tenant = saveTenant();
        var account = saveAccount(tenant);
        var phoneNumber = savePhoneNumber(account);
        var target = saveTarget(phoneNumber);

        messageRepository.save(
                prepareMessage(target)
                        .metaMessageId("wa.12345")
                        .trackingData("the-tracking-data")
        );

        var messageWithContext = messageRepository.save(
                prepareMessage(target)
                        .metaMessageContextId("wa.12345")
        );

        // when
        String trackingData = trackingDataResolver.resolveTrackingData(messageWithContext);

        // then
        assertEquals("the-tracking-data", trackingData);
    }

    @Test
    public void shouldReturnTrackingDataFromHighestContextIfThereIsContextWithTrackingData() {
        // given
        var tenant = saveTenant();
        var account = saveAccount(tenant);
        var phoneNumber = savePhoneNumber(account);
        var target = saveTarget(phoneNumber);

        messageRepository.save(
                prepareMessage(target)
                        .metaMessageId("wa.level.1")
                        .trackingData("the-tracking-data-level-1")
        );

        messageRepository.save(
                prepareMessage(target)
                        .metaMessageId("wa.level.2")
                        .metaMessageContextId("wa.level.1")
                        .trackingData("the-tracking-data-level-2")
        );

        messageRepository.save(
                prepareMessage(target)
                        .metaMessageId("wa.level.3")
                        .metaMessageContextId("wa.level.2")
                        .trackingData("the-tracking-data-level-3")
        );

        var messageWithContext = messageRepository.save(
                prepareMessage(target)
                        .metaMessageContextId("wa.level.3")
        );

        // when
        String trackingData = trackingDataResolver.resolveTrackingData(messageWithContext);

        // then
        assertEquals("the-tracking-data-level-1", trackingData);
    }

    @Test
    public void shouldReturnTrackingDataFromHighestContextWithNotNullTrackingData() {
        // given
        var tenant = saveTenant();
        var account = saveAccount(tenant);
        var phoneNumber = savePhoneNumber(account);
        var target = saveTarget(phoneNumber);

        messageRepository.save(
                prepareMessage(target)
                        .metaMessageId("wa.level.1")
                        .trackingData(null)
        );

        messageRepository.save(
                prepareMessage(target)
                        .metaMessageId("wa.level.2")
                        .metaMessageContextId("wa.level.1")
                        .trackingData("the-tracking-data-level-2")
        );

        messageRepository.save(
                prepareMessage(target)
                        .metaMessageId("wa.level.3")
                        .metaMessageContextId("wa.level.2")
                        .trackingData("the-tracking-data-level-3")
        );

        var messageWithContext = messageRepository.save(
                prepareMessage(target)
                        .metaMessageContextId("wa.level.3")
        );

        // when
        String trackingData = trackingDataResolver.resolveTrackingData(messageWithContext);

        // then
        assertEquals("the-tracking-data-level-2", trackingData);
    }

    private MetaTenant saveTenant() {
        return tenantRepository.save(
                new MetaTenant()
                        .setExternalId(randomUUID())
        );
    }

    private MetaAccount saveAccount(MetaTenant tenant) {
        return accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(randomUUID())
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
    }

    private MetaPhoneNumber savePhoneNumber(MetaAccount account) {
        return metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .externalId(randomUUID())
                        .source(randomUUID().toString())
                        .phoneNumber("fake")
                        .name("name")
        );
    }

    private MetaTarget saveTarget(MetaPhoneNumber phoneNumber) {
        return targetRepository.save(
                new MetaTarget()
                        .externalId(randomUUID())
                        .phoneNumber(phoneNumber)
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48123456789")
                        )
        );
    }

    private MetaMessage prepareMessage(MetaTarget target) {
        return new MetaTextMessage()
                .text("text message")
                .target(target)
                .externalId(randomUUID())
                .direction(INCOMING)
                .recentStatus(PREPARED);
    }
}
