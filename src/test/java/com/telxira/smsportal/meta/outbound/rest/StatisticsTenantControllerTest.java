package com.telxira.smsportal.meta.outbound.rest;

import com.telxira.smsportal.meta.MockedAuditingEntityListenerConfig;
import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.core.model.balance.CategoryData;
import com.telxira.smsportal.meta.core.model.balance.ConversationDataStatistics;
import com.telxira.smsportal.meta.core.model.balance.CountryData;
import com.telxira.smsportal.meta.core.model.balance.DailyData;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveDailyOverviewStatisticsFromMetaUseCase;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import org.jetbrains.annotations.NotNull;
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
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;


@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({
        MockedRabbitMqConfig.class,
        MockedAuditingEntityListenerConfig.class
})
@DirtiesContext
class StatisticsTenantControllerTest {

    @Autowired
    private WebTestClient webClient;
    @Autowired
    private MetaTenantEntityRepository tenantRepository;
    @Autowired
    private MetaAccountEntityRepository accountRepository;
    @MockBean
    RetrieveDailyOverviewStatisticsFromMetaUseCase retrieveDailyOverviewStatisticsUseCase;

    public static final String sampleResponse = """
            {
                "dailyStats": {
                    "2025-02-02": {
                        "countries": {
                            "PL": {
                                "categories": {
                                    "utility": { "amount": 2, "unitCost": 1.00, "totalCost": 2.00 },
                                    "authentication": { "amount": 3, "unitCost": 2.00, "totalCost": 6.00 },
                                    "service": { "amount": 4, "unitCost": 3.00, "totalCost": 12.00 }
                                },
                                "totalCostPerCountry": 20.00
                            },
                            "US": {
                                "categories": {
                                    "marketing": { "amount": 2, "unitCost": 20.1009, "totalCost": 40.2018  },
                                    "utility": { "amount": 2, "unitCost": 20.1009, "totalCost": 40.2018  },
                                    "authentication": { "amount": 2, "unitCost": 20.1009, "totalCost": 40.2018  },
                                    "service": { "amount": 2, "unitCost": 20.1009, "totalCost": 40.2018  }
                                },
                                "totalCostPerCountry": 160.8072
                            }
                        },
                        "totalCostPerDay": 180.8072,
                        "marketing" : 2,
                        "utility" : 4,
                        "service" : 6,
                        "authentication" : 5
         
                    }
                }
            }
            """;

    @Test
    void checkStatisticsFormat() {
        var businessAccount = UUID.randomUUID();
        LocalDate from = LocalDate.of(2024, 2, 1);
        LocalDate to = LocalDate.of(2024, 4, 1);
        ConversationDataStatistics stats = createSampleStats();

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

        when(retrieveDailyOverviewStatisticsUseCase.retrieveDailyOverviewStatisticsWithCostFromMeta(any(), any())).thenReturn(Mono.just(stats));
        var response = webClient.get()
                .uri("/api/{businessAccountId}/statistics/user-balance-overview?from={from}&to={to}", businessAccount, from, to)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        response.expectStatus().isOk().expectBody().json(sampleResponse);
    }

    private static @NotNull ConversationDataStatistics createSampleStats() {
        Map<ConversationCategory, CategoryData> plCategories = new HashMap<>();
        plCategories.put(ConversationCategory.UTILITY, new CategoryData(2, BigDecimal.valueOf(1)));
        plCategories.put(ConversationCategory.AUTHENTICATION, new CategoryData(3, BigDecimal.valueOf(2)));
        plCategories.put(ConversationCategory.SERVICE, new CategoryData(4, BigDecimal.valueOf(3)));

        Map<ConversationCategory, CategoryData> usCategories = new HashMap<>();
        usCategories.put(ConversationCategory.MARKETING, new CategoryData(2, BigDecimal.valueOf(20.1009)));
        usCategories.put(ConversationCategory.UTILITY, new CategoryData(2, BigDecimal.valueOf(20.1009)));
        usCategories.put(ConversationCategory.AUTHENTICATION, new CategoryData(2, BigDecimal.valueOf(20.1009)));
        usCategories.put(ConversationCategory.SERVICE, new CategoryData(2, BigDecimal.valueOf(20.1009)));

        CountryData plData = new CountryData(plCategories);
        CountryData usData = new CountryData(usCategories);

        Map<String, CountryData> countries = new HashMap<>();
        countries.put("PL", plData);
        countries.put("US", usData);

        Map<LocalDate, DailyData> dailyStats = new HashMap<>();
        dailyStats.put(LocalDate.of(2025, 2, 2), new DailyData(countries));

        return new ConversationDataStatistics(dailyStats);
    }

}