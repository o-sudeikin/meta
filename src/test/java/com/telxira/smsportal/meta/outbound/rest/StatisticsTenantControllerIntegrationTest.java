package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.service.analytics.ConversationAnalyticsService;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static java.time.ZoneOffset.UTC;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;


/**
 * Deprecated since Meta introduced new pricing analytics.
 */
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({MockedRabbitMqConfig.class})
@DirtiesContext
@Deprecated(forRemoval = true)
@Disabled
class StatisticsTenantControllerIntegrationTest {

    @Autowired
    private WebTestClient webClient;
    @Autowired
    private PricingRepository pricingRepository;
    @Autowired
    private MetaTenantEntityRepository tenantRepository;
    @Autowired
    private MetaAccountEntityRepository accountRepository;

    @MockBean
    private ConversationAnalyticsService conversationAnalyticsService;

    public static final String emptyRespones = """
                {"dailyStats":{}}
            """;

    public static final String sampleResponse = """
            {
                    "dailyStats":{
                       "2022-12-04":{
                          "countries":{
                             "PL":{
                                "categories":{
                                   "authentication":{
                                      "amount":0,
                                      "unitCost":0.3000,
                                      "totalCost":0.0000
                                   },
                                   "marketing":{
                                      "amount":876,
                                      "unitCost":0.1000,
                                      "totalCost":87.6000
                                   },
                                   "service":{
                                      "amount":123,
                                      "unitCost":0.4000,
                                      "totalCost":49.2000
                                   }
                                },
                                "totalCostPerCountry":136.8000
                             }
                          },
                          "service":123,
                          "marketing":876,
                          "totalCostPerDay":136.8000,
                          "authentication":0,
                          "utility":0
                       },
                       "2022-12-01":{
                          "countries":{
                             "FR":{
                                "categories":{
                                   "service":{
                                      "amount":33,
                                      "unitCost":8.4100,
                                      "totalCost":277.5300
                                   },
                                   "utility":{
                                      "amount":11,
                                      "unitCost":5.2100,
                                      "totalCost":57.3100
                                   }
                                },
                                "totalCostPerCountry":334.8400
                             },
                             "PL":{
                                "categories":{
                                   "service":{
                                      "amount":66,
                                      "unitCost":0.4000,
                                      "totalCost":26.4000
                                   }
                                },
                                "totalCostPerCountry":26.4000
                             }
                          },
                          "service":99,
                          "marketing":0,
                          "totalCostPerDay":361.2400,
                          "authentication":0,
                          "utility":11
                       }
                    }
                 }
            """;

    @Test
    void shouldReturnEmptyList() {
        var businessAccount = UUID.randomUUID();
        LocalDate from = LocalDate.of(2022, 12, 1);
        LocalDate to = LocalDate.of(2022, 12, 3);

        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(businessAccount)
        );
        accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId(String.valueOf(businessAccount))
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(businessAccount)
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", String.valueOf(businessAccount));

        // given

        when(conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(any()))
                .thenReturn(Mono.just(new ConversationAnalytics(List.of())));


        var response = webClient.get()
                .uri("/api/{businessAccountId}/statistics/user-balance-overview?from={from}&to={to}", businessAccount, from, to)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        response.expectStatus().isOk().expectBody().json(emptyRespones);

    }

    @Test
    void shouldReturnExceptionIfPricingIsNotSetForDataFromMeta() {
        var businessAccount = UUID.randomUUID();
        LocalDate from = LocalDate.of(2022, 12, 1);
        LocalDate to = LocalDate.of(2022, 12, 3);
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(businessAccount)
        );
        accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId(String.valueOf(businessAccount))
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(businessAccount)
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", String.valueOf(businessAccount));

        mockDataFromMeta();

        var response = webClient.get()
                .uri("/api/{businessAccountId}/statistics/user-balance-overview?from={from}&to={to}", businessAccount, from, to)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();
        response.expectStatus().is5xxServerError();
    }

    @Test
    void shouldReturnList() {
        var businessAccount = UUID.randomUUID();
        LocalDate from = LocalDate.of(2022, 12, 1);
        LocalDate to = LocalDate.of(2022, 12, 5);
        Pricing pricingForPoland = Pricing.builder()
                .businessAccountId(String.valueOf(businessAccount))
                .schedule(new PricingSchedule(from, to))
                .country(new Country(48))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.4")))
                .build();
        Pricing pricingForFrance = Pricing.builder()
                .businessAccountId(String.valueOf(businessAccount))
                .schedule(new PricingSchedule(from, to))
                .country(new Country(33))
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("2.11"),
                                new BigDecimal("5.21"),
                                new BigDecimal("6.31"),
                                new BigDecimal("6.31"),
                                new BigDecimal("8.41")))
                .build();

        pricingRepository.save(pricingForPoland);
        pricingRepository.save(pricingForFrance);
        var tenant = tenantRepository.save(
                new MetaTenant()
                        .setExternalId(businessAccount)
        );
        accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId(String.valueOf(businessAccount))
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(businessAccount)
                        .webhookVerifyToken("the_token")
                        .appId("appId")
        );
        String jwtToken = BackendTokenGenerator
                .createUserTokenWithAppId("userName", "appId", String.valueOf(businessAccount));

        mockDataFromMeta();

        var response = webClient.get()
                .uri("/api/{businessAccountId}/statistics/user-balance-overview?from={from}&to={to}", businessAccount, from, to)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();
        response.expectStatus().isOk().expectBody().json(sampleResponse);
    }

    private void mockDataFromMeta() {
        when(conversationAnalyticsService.retrieveConversationAnalyticsForPeriod(any()))
                .thenReturn(Mono.just(new ConversationAnalytics(List.of(
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 1)),
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                11,
                                ConversationType.REGULAR,
                                "FR",
                                12.34,
                                "UTILITY"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 1)),
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                33,
                                ConversationType.FREE_TIER,
                                "FR",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 1)),
                                toStartDayInstant(LocalDate.of(2022, 12, 2)),
                                66,
                                ConversationType.FREE_ENTRY,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 4)),
                                toStartDayInstant(LocalDate.of(2022, 12, 5)),
                                123,
                                ConversationType.FREE_TIER,
                                "PL",
                                12.34,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 4)),
                                toStartDayInstant(LocalDate.of(2022, 12, 5)),
                                876,
                                ConversationType.REGULAR,
                                "PL",
                                12.34,
                                "MARKETING"),
                        new ConversationAnalyticsDataPoint(
                                toStartDayInstant(LocalDate.of(2022, 12, 4)),
                                toStartDayInstant(LocalDate.of(2022, 12, 5)),
                                0,
                                ConversationType.FREE_ENTRY,
                                "PL",
                                12.34,
                                "AUTHENTICATION")))));
    }


    private static Instant toStartDayInstant(LocalDate date) {
        return Instant.from(date.atStartOfDay().atOffset(UTC));
    }

}