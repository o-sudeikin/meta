package com.telxira.smsportal.meta.core.usecase;

import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.MessagingSystem;
import com.telxira.smsportal.meta.core.vo.AccountId;
import com.telxira.smsportal.meta.core.vo.TargetId;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.expose.UnreadConversationDTO;
import com.telxira.smsportal.meta.outbound.messaging.AMQPConfig;
import com.telxira.smsportal.meta.outbound.persistence.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@MockBeans({@MockBean(AMQPConfig.class), @MockBean(MessagingSystem.class)})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Disabled
class UnreadConversationGetUseCaseTest {
    private static final UUID TENANT_EXTERNAL_ID = UUID.randomUUID();
    private static final UUID ACCOUNT_EXTERNAL_ID = UUID.randomUUID();
    private static final UUID TARGET_EXTERNAL_ID = UUID.randomUUID();
    private static final Instant MESSAGE_CREATED_AT = Instant.now();

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaPhoneNumberEntityRepository phoneNumberRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageEntityRepository messageRepository;

    @Autowired
    private MessageLastFetchTimeEntityRepository messageLastFetchTimeRepository;

    @Autowired
    private UnreadConversationGetUseCase unreadConversationGetUseCase;

    @BeforeEach
    void setUp() {
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(TENANT_EXTERNAL_ID)
        );

        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(ChannelType.WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );

        var phoneNumber = phoneNumberRepository.save(
                new MetaPhoneNumber()
                        .account(account)
                        .source("3142592")
                        .externalId(ACCOUNT_EXTERNAL_ID)
        );

        var target = targetRepository.save(
                new MetaTarget()
                        .externalId(TARGET_EXTERNAL_ID)
                        .phoneNumber(phoneNumber)
                        .metaDestination(
                                new MetaDestination()
                                        .destination("1111188777666")
                        )
        );

        messageRepository.save(
                new MetaTextMessage("message content")
                        .externalId(UUID.randomUUID())
                        .metaMessageId("wa.id")
                        .target(target)
                        .direction(MessageDirection.INCOMING)
                        .recentStatus(StatusType.DELIVERED)
                        .createdAt(MESSAGE_CREATED_AT)
        );
    }

    @AfterEach
    void tearDown() {
        messageLastFetchTimeRepository.deleteAll();
        messageRepository.deleteAll();
        targetRepository.deleteAll();
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @Test
    void shouldReturnUnreadConversationWhenAtLeastOneUnreadMessageExists() {
        // given
        var metaMessageLastFetchTime = createTestingMetaMessageLastFetchTime();
        metaMessageLastFetchTime.setLastFetchTime(MESSAGE_CREATED_AT.minusSeconds(30));
        messageLastFetchTimeRepository.save(metaMessageLastFetchTime);

        // when
        final var result = unreadConversationGetUseCase.findAllByExternalTenantId(TENANT_EXTERNAL_ID);

        // then
        assertThat(result)
                .isNotNull()
                .hasSize(1)
                .contains(new UnreadConversationDTO(ACCOUNT_EXTERNAL_ID, TARGET_EXTERNAL_ID));
    }

    @Test
    void shouldReturnEmptyUnreadConversationListWhenThereAreNoUnreadMessages() {
        // given
        var metaMessageLastFetchTime = createTestingMetaMessageLastFetchTime();
        metaMessageLastFetchTime.setLastFetchTime(MESSAGE_CREATED_AT.plusSeconds(30));
        messageLastFetchTimeRepository.save(metaMessageLastFetchTime);

        // when
        final var result = unreadConversationGetUseCase.findAllByExternalTenantId(TENANT_EXTERNAL_ID);

        // then
        assertThat(result).isNotNull().isEmpty();
    }

    private MetaMessageLastFetchTime createTestingMetaMessageLastFetchTime() {
        return MetaMessageLastFetchTime.of(AccountId.of(ACCOUNT_EXTERNAL_ID), TargetId.of(TARGET_EXTERNAL_ID));
    }
}