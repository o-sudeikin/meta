package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.UUID;

import static java.util.UUID.randomUUID;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
class MetaAccountControllerTest {

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @AfterEach
    void tearDown() {
        accountRepository.deleteAll();
        tenantRepository.deleteAll();
    }

    @WithMockUser(roles = "ADMIN")
    @ParameterizedTest
    @EnumSource(ChannelType.class)
    void shouldDisableAccount(ChannelType channel) {
        // given
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(channel)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );

        this.webClient
                // when
                .put().uri("/api/accounts/{accountExternalId}/disable", account.businessAccountId()).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON);

        var foundAccount = accountRepository.findByBusinessAccountId(account.businessAccountId());

        assertTrue(foundAccount.isPresent());
        assertTrue(foundAccount.get().isDisabled());
    }

    @WithMockUser(roles = "ADMIN")
    @ParameterizedTest
    @EnumSource(ChannelType.class)
    public void shouldEnableAccount(ChannelType channel) {
        // given
        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(channel)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .isDisabled(true)
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );

        this.webClient
                // when
                .put().uri("/api/accounts/{accountExternalId}/enable", account.businessAccountId()).exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON);

        var foundAccount = accountRepository.findByBusinessAccountId(account.businessAccountId());

        assertTrue(foundAccount.isPresent());
        assertFalse(foundAccount.get().isDisabled());
    }
}
