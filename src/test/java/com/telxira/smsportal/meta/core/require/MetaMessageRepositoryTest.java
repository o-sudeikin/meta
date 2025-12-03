package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.DatabaseTest;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.outbound.persistence.JpaMetaMessageEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaMessageEntityRepository;
import jakarta.annotation.PostConstruct;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.StatusType.*;
import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.*;

class MetaMessageRepositoryTest
        extends DatabaseTest {

    @Autowired
    private MetaMessageEntityRepository metaMessageEntityRepository;

    private MetaMessageRepository messageRepository;

    @PostConstruct
    public void init() {
        messageRepository = new JpaMetaMessageEntityRepository(metaMessageEntityRepository);
    }

    @Test
    public void shouldSaveTextMessage() {
        // given
        var tenant = entityManager.persist(tenant());
        var account = entityManager.persist(account(tenant));
        var phoneNumber = entityManager.persist(phoneNumber(account));
        var target = entityManager.persist(target(phoneNumber));

        var message = new MetaTextMessage("message content")
                .externalId(randomUUID())
                .target(target)
                .direction(OUTGOING)
                .recentStatus(DELIVERED);

        // when
        var savedMessage = messageRepository.save(message);

        // then
        assertNotNull(savedMessage.id());
    }

    @Test
    public void shouldNotSaveTwoMessagesWithTheSameMetaMessageId() {
        // given
        var metaMessageId = "msg.id";

        var tenant = entityManager.persist(tenant());
        var account = entityManager.persist(account(tenant));
        var phoneNumber = entityManager.persist(phoneNumber(account));
        var target = entityManager.persist(target(phoneNumber));
        var message1 = new MetaTextMessage("message 1")
                .externalId(randomUUID())
                .target(target)
                .direction(OUTGOING)
                .recentStatus(READ)
                .metaMessageId(metaMessageId);
        var message2 = new MetaTextMessage("message 2")
                .externalId(randomUUID())
                .target(target)
                .direction(OUTGOING)
                .recentStatus(DELIVERED)
                .metaMessageId(metaMessageId);

        messageRepository.save(message1);

        // expect
        var exception = assertThrows(DataIntegrityViolationException.class, () -> messageRepository.save(message2));

        assertEquals(
                "meta_message.UK_meta_message_id",
                ((ConstraintViolationException) exception.getCause()).getConstraintName()
        );
    }

    @Test
    public void shouldFindMessageByMetaMessageId() {
        // given
        var metaMessageId = "msg.id";

        var tenant = entityManager.persist(tenant());
        var account = entityManager.persist(account(tenant));
        var phoneNumber = entityManager.persist(phoneNumber(account));
        var target = entityManager.persist(target(phoneNumber));
        var message = entityManager.persist(
                new MetaTextMessage("message content")
                        .externalId(randomUUID())
                        .target(target)
                        .direction(OUTGOING)
                        .recentStatus(SENT)
                        .metaMessageId(metaMessageId)
        );

        // when
        var foundMessage = messageRepository.findByMetaMessageId(metaMessageId);

        // then
        assertTrue(foundMessage.isPresent());
        assertEquals(message.id(), foundMessage.get().id());
        assertEquals(metaMessageId, foundMessage.get().metaMessageId());
    }

    @Test
    public void shouldFindMessageByExternalId() {
        // given
        var messageExternalId = randomUUID();

        var tenant = entityManager.persist(tenant());
        var account = entityManager.persist(account(tenant));
        var phoneNumber = entityManager.persist(phoneNumber(account));
        var target = entityManager.persist(target(phoneNumber));
        var message = entityManager.persist(
                new MetaTextMessage("message content")
                        .externalId(messageExternalId)
                        .target(target)
                        .direction(OUTGOING)
                        .recentStatus(NEW)
        );

        // when
        var foundMessage = messageRepository.findByExternalId(messageExternalId);

        // then
        assertTrue(foundMessage.isPresent());
        assertEquals(message.id(), foundMessage.get().id());
        assertEquals(messageExternalId, foundMessage.get().externalId());
    }

    @Test
    public void shouldFindMessageById() {
        // given
        var tenant = entityManager.persist(tenant());
        var account = entityManager.persist(account(tenant));
        var phoneNumber = entityManager.persist(phoneNumber(account));
        var target = entityManager.persist(target(phoneNumber));
        var message = entityManager.persist(
                new MetaTextMessage("message content")
                        .externalId(randomUUID())
                        .target(target)
                        .direction(OUTGOING)
                        .recentStatus(PREPARED)
        );

        // when
        var foundMessage = messageRepository.findById(message.id());

        // then
        assertTrue(foundMessage.isPresent());
        assertEquals(message.id(), foundMessage.get().id());
    }

    private MetaTenant tenant() {
        return new MetaTenant()
                .setExternalId(randomUUID());
    }

    private MetaAccount account(MetaTenant tenant) {
        return new MetaAccount()
                .tenant(tenant)
                .channel(WHATSAPP)
                .businessAccountId("123456")
                .accessToken("345678")
                .externalId(randomUUID())
                .metaAppId("123321")
                .appId("appid")
                .webhookVerifyToken("the_token");
    }

    private MetaPhoneNumber phoneNumber(MetaAccount account) {
        return new MetaPhoneNumber()
                .source("234567")
                .externalId(randomUUID())
                .account(account)
                .phoneNumber("fake")
                .name("name");
    }

    private MetaTarget target(MetaPhoneNumber phoneNumber) {
        return new MetaTarget()
                .externalId(randomUUID())
                .phoneNumber(phoneNumber)
                .metaDestination(
                        new MetaDestination()
                                .countryCode(48)
                                .destination("48123456789")
                );
    }
}
