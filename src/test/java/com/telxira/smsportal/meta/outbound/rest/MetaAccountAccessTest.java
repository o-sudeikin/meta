package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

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
public class MetaAccountAccessTest {

    @Autowired
    private WebTestClient webClient;

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminShouldHaveAccessToGetAccount() {
        webClient.get()
                .uri("/api/accounts/e48cf347-3aba-4bd8-80ad-72a7460ab0e5")
                .exchange().expectStatus().isOk();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldHaveAccessToGetAllAccountsForTenant() {
        webClient.get()
                .uri("/api/tenants/e48cf347-3aba-4bd8-80ad-72a7460ab0e5/accounts")
                .exchange().expectStatus().isOk();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotHaveAccessToGetAccount() {
        webClient.get()
                .uri("/api/accounts/e48cf347-3aba-4bd8-80ad-72a7460ab0e5")
                .exchange().expectStatus().isForbidden();

    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotHaveAccessToGetAllAccounts() {
        webClient.get()
                .uri("/api/accounts")
                .exchange().expectStatus().isForbidden();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotBeAbleToCreateAccount() {
        webClient.post()
                .uri("/api/accounts").contentType(APPLICATION_JSON)
                .bodyValue("""
                                {
                                  "tenantId": "00000001-0001-0001-0001-000000000001",
                                  "channel": "WHATSAPP",
                                  "name": "update test",
                                  "businessAccountId": "ba.id",
                                  "source": "100001",
                                  "accessToken": "access token",
                                  "webhookVerifyToken": "webhookVerifyToken",
                                  "appId": "appId",
                                  "metaAppId": "metaAppId"
                                }
                        """)
                .exchange().expectStatus().isForbidden();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotBeAbleToEditAccount() {
        webClient.put()
                .uri("/api/accounts/e48cf347-3aba-4bd8-80ad-72a7460ab0e5").contentType(APPLICATION_JSON)
                .bodyValue("""
                                {
                                  "tenantId": "00000001-0001-0001-0001-000000000001",
                                  "channel": "WHATSAPP",
                                  "name": "update test",
                                  "businessAccountId": "ba.id",
                                  "source": "100001",
                                  "accessToken": "access token",
                                  "webhookVerifyToken": "webhookVerifyToken",
                                  "appId": "appId",
                                  "metaAppId": "metaAppId"
                                }
                        """)
                .exchange().expectStatus().isForbidden();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotBeAbleToEnableAccount() {
        webClient.put()
                .uri("/api/accounts/e48cf347-3aba-4bd8-80ad-72a7460ab0e5/enable")
                .exchange().expectStatus().isForbidden();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotBeAbleToDisableAccount() {
        webClient.put()
                .uri("/api/accounts/e48cf347-3aba-4bd8-80ad-72a7460ab0e5/disable")
                .exchange().expectStatus().isForbidden();
    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotBeAbleToDeleteAccount() {
        webClient.delete()
                .uri("/api/accounts/e48cf347-3aba-4bd8-80ad-72a7460ab0e5")
                .exchange().expectStatus().isForbidden();
    }

}
