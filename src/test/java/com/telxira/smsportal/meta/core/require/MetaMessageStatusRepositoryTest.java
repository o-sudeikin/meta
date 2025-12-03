package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.DatabaseTest;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.persistence.JpaMetaMessageStatusEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaMessageStatusEntityRepository;
import jakarta.annotation.PostConstruct;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusType.PREPARED;
import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MetaMessageStatusRepositoryTest extends DatabaseTest {

    @Autowired
    private MetaMessageStatusEntityRepository metaMessageStatusEntityRepository;

    private MetaMessageStatusRepository statusRepository;

    @PostConstruct
    public void init() {
        statusRepository = new JpaMetaMessageStatusEntityRepository(metaMessageStatusEntityRepository);
    }

    @ParameterizedTest
    @EnumSource(StatusType.class)
    public void shouldSaveMessageStatus(StatusType statusType) {
        // given
        var tenant = entityManager.persist(
                new MetaTenant()
                        .setExternalId(randomUUID())
        );
        var account = entityManager.persist(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("111")
                        .accessToken("333")
                        .externalId(randomUUID())
                        .metaAppId("123321")
                        .appId("appid")
                        .webhookVerifyToken("the_token")
        );

        MetaPhoneNumber phoneNumber = entityManager.persist(
                new MetaPhoneNumber()
                        .externalId(randomUUID())
                        .account(account)
                        .source("222")
                        .phoneNumber("fake")
                        .name("name")
                        .status(PhoneNumberStatus.DISCONNECTED)
        );

        var target = entityManager.persist(
                new MetaTarget()
                        .externalId(randomUUID())
                        .phoneNumber(phoneNumber)
                        .metaDestination(
                                new MetaDestination()
                                        .countryCode(48)
                                        .destination("48123456789")
                        )
        );
        var message = entityManager.persist(
                new MetaTextMessage("message content")
                        .externalId(UUID.randomUUID())
                        .target(target)
                        .direction(OUTGOING)
                        .recentStatus(PREPARED)
        );

        var status = new MetaMessageStatus()
                .message(message)
                .messageStatus(statusType);

        // when
        var savedStatus = statusRepository.save(status);

        // then
        assertNotNull(savedStatus.id());
    }
}
