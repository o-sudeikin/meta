package com.telxira.smsportal.meta.inbound.rest.tenancy;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaPhoneNumberEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.UUID;

import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@WithMockUser
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@AutoConfigureWebTestClient
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@Disabled("These tests are unstable -- need fixing")
class MetaAccountControllerTest {

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaAccountEntityRepository metaAccountRepository;

    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @Autowired
    private MetaTenantEntityRepository metaTenantEntityRepository;

    private MetaTenant tenant;
    private MetaAccount account;

    @BeforeEach
    void setUp() {
        tenant = metaTenantEntityRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.fromString("223e4567-e89b-12d3-a456-426614174010"))
        );

        account = metaAccountRepository.save(new MetaAccount()
                .tenant(tenant)
                .channel(ChannelType.WHATSAPP)
                .businessAccountId("111")
                .accessToken("333")
                .metaAppId("123321")
                .appId("appid")
                .webhookVerifyToken("the_token"));
    }

    @AfterEach
    void tearDown() {
        metaPhoneNumberEntityRepository.deleteAll();
        metaAccountRepository.deleteAll();
        metaTenantEntityRepository.deleteAll();
    }

    @Test
    void shouldReturnEmptyList() {
        webClient.get().uri("/api/accounts/{businessAccountId}/phone_numbers", "123456")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json("[]");
    }

    @Test
    void shouldReturnListOfPhoneNumbers() {
        String source = "12345";
        String source2 = "54321";

        UUID externalId = UUID.randomUUID();
        UUID externalId2 = UUID.randomUUID();

        MetaPhoneNumber phoneNumber = metaPhoneNumberEntityRepository.save(
                MetaPhoneNumber.builder()
                        .externalId(externalId)
                        .account(account)
                        .source(source)
                        .phoneNumber("+123456789")
                        .name("Test Number 1")
                        .status(PhoneNumberStatus.CONNECTED)
                        .isActive(true)
                        .build());

        MetaPhoneNumber phoneNumber1 = metaPhoneNumberEntityRepository.save(
                MetaPhoneNumber.builder()
                        .externalId(externalId2)
                        .account(account)
                        .source(source2)
                        .phoneNumber("+987654321")
                        .name("Test Number 2")
                        .status(PhoneNumberStatus.DISCONNECTED)
                        .isActive(false)
                        .build());

        webClient.get().uri("/api/accounts/{businessAccountId}/phone_numbers", "111")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json(String.format("""
                                [
                                    {
                                        "businessAccountId": "111",
                                        "externalId": "%s",
                                        "phoneNumberId": "%s",
                                        "phoneNumber": "+123456789",
                                        "name": "Test Number 1",
                                        "status": "CONNECTED",
                                        "isActive": true
                                    }
                                ]
                        """, externalId, source, externalId2, source2), true);
    }

    @Test
    void shouldReturnEmptyPhoneNumberListForValidAccountWithoutPhoneNumbers() {
        webClient.get().uri("/api/accounts/{businessAccountId}/phone_numbers", "111")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json("[]");
    }
}
