package com.telxira.smsportal.meta.inbound.integration;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppAnalyticsClient;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.AuditingHandler;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import java.util.List;

import static com.telxira.smsportal.meta.DbResetUtils.restoreDefaultDataBaseState;
import static java.util.UUID.randomUUID;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;

@DirtiesContext
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
@Disabled
class StatisticsTenantControllerIntegrationTest {

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @MockBean
    private DateTimeProvider dateTimeProvider;

    @SpyBean
    private AuditingHandler handler;

    @MockBean
    private WhatsAppAnalyticsClient whatsAppAnalyticsClient;

    @BeforeEach
    void setUp() {
        restoreDefaultDataBaseState();
        handler.setDateTimeProvider(dateTimeProvider);
    }

    @Test
    void checkIfBlockIsNotUsedInThreadParallel_month_current() {
        // given
        var businessAccountId = "4b5c1551on";
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(ChannelType.WHATSAPP)
                        .businessAccountId(businessAccountId)
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .isDisabled(false)
                        .externalId(randomUUID())
                        .webhookVerifyToken("the_token")
                        .tenant(tenant)
                        .appId("appId")
        );

        when(whatsAppAnalyticsClient.retrieveConversationAnalytics(any(), any()))
                .thenReturn(new ConversationAnalytics(List.of()));

        // when
        var response = webClient.get()
                .uri("/api/statistics/month/current?businessAccountId={businessAccountId}", businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk();
    }

    @Test
    void checkIfBlockIsNotUsedInThreadParallel_year_current() {
        // given
        var businessAccountId = "4b5c1551on";
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(ChannelType.WHATSAPP)
                        .businessAccountId(businessAccountId)
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .isDisabled(false)
                        .externalId(randomUUID())
                        .webhookVerifyToken("the_token")
                        .tenant(tenant)
                        .appId("appId")
        );

        when(whatsAppAnalyticsClient.retrieveConversationAnalytics(any(), any()))
                .thenReturn(new ConversationAnalytics(List.of()));

        // when
        var response = webClient.get()
                .uri("/api/statistics/year/current?businessAccountId={businessAccountId}", businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk();
    }

}