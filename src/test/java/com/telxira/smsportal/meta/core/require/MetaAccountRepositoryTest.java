package com.telxira.smsportal.meta.core.require;

import com.telxira.smsportal.meta.DatabaseTest;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.JpaMetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import jakarta.annotation.PostConstruct;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.*;

class MetaAccountRepositoryTest
        extends DatabaseTest {

    @Autowired
    private MetaAccountEntityRepository accountEntityRepository;

    private MetaAccountRepository accountRepository;

    @PostConstruct
    public void init() {
        accountRepository = new JpaMetaAccountEntityRepository(accountEntityRepository);
    }

    @Test
    public void shouldFindAccountByBusinessAccountId() {
        // given
        var tenant = entityManager.persist(new MetaTenant().setExternalId(randomUUID()));

        var externalId = UUID.randomUUID();

        MetaAccount metaAccount = entityManager.persist(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("111")
                        .accessToken("333")
                        .externalId(UUID.randomUUID())
                        .metaAppId("123321")
                        .appId("appid")
                        .webhookVerifyToken("the_token")
        );

        entityManager.persist(
                new MetaPhoneNumber()
                        .externalId(externalId)
                        .account(metaAccount)
                        .source("222")
                        .phoneNumber("fake")
                        .name("name")
        );

        // when
        var account = accountRepository.findByBusinessAccountId("111");

        // then
        assertTrue(account.isPresent());
        assertEquals("111", account.get().businessAccountId());
    }

    @Test
    public void shouldNotFindAccountByNotExistingBusinessAccountId() {
        // given
        var notExistingExternalId = "12345";

        // when
        var account = accountRepository.findByBusinessAccountId(notExistingExternalId);

        // then
        assertFalse(account.isPresent());
    }

    @Test
    public void shouldNotSaveTwoAccountsWithTheSameBusinessAccountId() {
        // given
        var tenant = entityManager.persist(new MetaTenant().setExternalId(randomUUID()));

        var account1 = new MetaAccount()
                .tenant(tenant)
                .channel(WHATSAPP)
                .businessAccountId("111")
                .accessToken("333")
                .metaAppId("123321")
                .externalId(UUID.randomUUID())
                .appId("appid")
                .webhookVerifyToken("the_token");

        var account2 = new MetaAccount()
                .tenant(tenant)
                .channel(WHATSAPP)
                .businessAccountId("111")
                .accessToken("666")
                .externalId(UUID.randomUUID())
                .tenant(tenant)
                .metaAppId("123321")
                .appId("appid")
                .webhookVerifyToken("the_token");


        accountEntityRepository.save(account1);

        // expect
        var exception = assertThrows(DataIntegrityViolationException.class,
                () -> accountEntityRepository.save(account2));

        assertEquals(
                "meta_account.UK_business_account_id",
                ((ConstraintViolationException) exception.getCause()).getConstraintName()
        );
    }
}
