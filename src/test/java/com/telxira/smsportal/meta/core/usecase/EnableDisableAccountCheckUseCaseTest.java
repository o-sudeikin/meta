package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.usecase.AcceptMessageUseCase.MessageChecker.CheckResult;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusType.SENT;
import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class EnableDisableAccountCheckUseCaseTest {

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private EnableDisableAccountCheckUseCase enableDisableAccountCheckUseCase;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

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
    void shouldProceedMessage() {
        ChannelType channel = ChannelType.WHATSAPP;
        // given
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(channel)
                        .businessAccountId("ba.id2")
                        .accessToken("TheAcCeSsToKen")
                        .externalId(randomUUID())
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(randomUUID())
                        .source("3142592123")
                        .account(account)
                        .phoneNumber("fake")
                        .name("name")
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
                        .recentStatus(SENT)
                        .direction(OUTGOING)
                        .build());
        // when
        CheckResult checkResult = enableDisableAccountCheckUseCase.canProcessMessage(phoneNumber, message);

        // then
        assertFalse(checkResult.rejected());
    }

    @Test
    void shouldRejectMessage() {
        // given
        ChannelType channel = ChannelType.WHATSAPP;
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(channel)
                        .businessAccountId("ba.id1")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .isDisabled(true)
                        .externalId(randomUUID())
                        .webhookVerifyToken("the_token")
                        .tenant(tenant)
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
                        .source("3142592321")
                        .account(account)
                        .phoneNumber("fake")
                        .name("name")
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
                        .recentStatus(SENT)
                        .direction(OUTGOING)
                        .build());
        // when
        CheckResult checkResult = enableDisableAccountCheckUseCase.canProcessMessage(phoneNumber, message);

        // then
        assertTrue(checkResult.rejected());
        assertEquals("Account ba.id1 is disabled", checkResult.reason());
    }

}
