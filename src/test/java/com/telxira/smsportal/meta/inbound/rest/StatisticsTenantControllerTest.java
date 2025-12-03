package com.telxira.smsportal.meta.inbound.rest;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.authorization.BackendTokenGenerator;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.MetaMessageStatus;
import com.telxira.smsportal.meta.core.model.message.WhatsAppMessageConversation;
import com.telxira.smsportal.meta.core.model.message.typed.MetaImageMessage;
import com.telxira.smsportal.meta.core.model.message.typed.MetaTextMessage;
import com.telxira.smsportal.meta.core.require.MetaAccountRepository;
import com.telxira.smsportal.meta.core.require.MetaMessageRepository;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveCurrentMonthMessagingStatisticsUseCase;
import com.telxira.smsportal.meta.core.usecase.analytics.RetrieveCurrentYearMessageCountUseCase;
import com.telxira.smsportal.meta.expose.ConversationCategory;
import com.telxira.smsportal.meta.expose.StatusType;
import com.telxira.smsportal.meta.outbound.persistence.*;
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
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

import static com.telxira.smsportal.meta.DbResetUtils.restoreDefaultDataBaseState;
import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static com.telxira.smsportal.meta.core.model.MessageDirection.INCOMING;
import static com.telxira.smsportal.meta.core.model.MessageDirection.OUTGOING;
import static com.telxira.smsportal.meta.expose.ConversationCategory.SERVICE;
import static com.telxira.smsportal.meta.expose.ConversationCategory.UTILITY;
import static com.telxira.smsportal.meta.expose.StatusType.DELIVERED;
import static com.telxira.smsportal.meta.expose.StatusType.READ;
import static com.telxira.smsportal.meta.expose.StatusType.SENT;
import static java.time.Instant.parse;
import static java.util.UUID.randomUUID;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@DirtiesContext
@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
@Disabled
class StatisticsTenantControllerTest {

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private MetaTenantEntityRepository tenantRepository;

    @Autowired
    private MetaAccountRepository accountRepository;

    @Autowired
    private MetaTargetEntityRepository targetRepository;

    @Autowired
    private MetaMessageRepository messageRepository;

    @Autowired
    private PriceListEntityRepository priceListRepository;

    @Autowired
    private MetaMessageStatusEntityRepository statusRepository;

    @Autowired
    private WhatsappPriceListMonthlyFeeEntityRepository priceListMonthlyFeeRepository;

    @MockBean
    private DateTimeProvider dateTimeProvider;

    @SpyBean
    private AuditingHandler handler;

    @MockBean
    private RetrieveCurrentMonthMessagingStatisticsUseCase retrieveCurrentMonthMessagingStatisticsUseCase;

    @MockBean
    private RetrieveCurrentYearMessageCountUseCase retrieveCurrentYearMessageCountUseCase;

    @Autowired
    private MetaPhoneNumberEntityRepository metaPhoneNumberEntityRepository;

    @BeforeEach
    void setUp() {
        restoreDefaultDataBaseState();
        handler.setDateTimeProvider(dateTimeProvider);
    }

    @Test
    void shouldGetAdminBalanceOverviewWithoutTenant() {
        // given
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        // when
        webClient
                .get()
                .uri("/api/statistics/user-balance-overview?appId={appId}&from={from}&to={to}",
                        "sms-portal",
                        "2023-05-01",
                        "2023-05-31")
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().json("""
                        {
                           "dailyStats":{
                              "2023-05-01":0,
                              "2023-05-02":0,
                              "2023-05-03":0,
                              "2023-05-04":0,
                              "2023-05-05":0,
                              "2023-05-06":0,
                              "2023-05-07":0,
                              "2023-05-08":0,
                              "2023-05-09":0,
                              "2023-05-10":0,
                              "2023-05-11":0,
                              "2023-05-12":0,
                              "2023-05-13":0,
                              "2023-05-14":0,
                              "2023-05-15":0,
                              "2023-05-16":0,
                              "2023-05-17":0,
                              "2023-05-18":0,
                              "2023-05-19":0,
                              "2023-05-20":0,
                              "2023-05-21":0,
                              "2023-05-22":0,
                              "2023-05-23":0,
                              "2023-05-24":0,
                              "2023-05-25":0,
                              "2023-05-26":0,
                              "2023-05-27":0,
                              "2023-05-28":0,
                              "2023-05-29":0,
                              "2023-05-30":0,
                              "2023-05-31":0
                           },
                           "allConversationCount":0,
                           "authenticationConversationCount":0,
                           "marketingConversationCount":0,
                           "utilityConversationCount":0,
                           "serviceConversationCount":0,
                           "totalUsage":0,
                           "balance":0,
                           "revenue":0
                        }
                        """, true);
    }


    @Test
    void shouldGetAdminBalanceOverviewWithoutMessagesAndPriceListTenant() {
        // given
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        tenantRepository.save(
                new MetaTenant()
                        .setExternalId(UUID.randomUUID())
        );

        // when
        webClient
                .get()
                .uri("/api/statistics/user-balance-overview?appId={appId}&from={from}&to={to}",
                        "sms-portal",
                        "2023-05-01",
                        "2023-05-31")
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().json("""
                        {"dailyStats":
                            {
                                "2023-05-01":0,
                                "2023-05-02":0,
                                "2023-05-03":0,
                                "2023-05-04":0,
                                "2023-05-05":0,
                                "2023-05-06":0,
                                "2023-05-07":0,
                                "2023-05-08":0,
                                "2023-05-09":0,
                                "2023-05-10":0,
                                "2023-05-11":0,
                                "2023-05-12":0,
                                "2023-05-13":0,
                                "2023-05-14":0,
                                "2023-05-15":0,
                                "2023-05-16":0,
                                "2023-05-17":0,
                                "2023-05-18":0,
                                "2023-05-19":0,
                                "2023-05-20":0,
                                "2023-05-21":0,
                                "2023-05-22":0,
                                "2023-05-23":0,
                                "2023-05-24":0,
                                "2023-05-25":0,
                                "2023-05-26":0,
                                "2023-05-27":0,
                                "2023-05-28":0,
                                "2023-05-29":0,
                                "2023-05-30":0,
                                "2023-05-31":0
                            },
                            "allConversationCount":0,
                            "authenticationConversationCount":0,
                            "marketingConversationCount":0,
                            "utilityConversationCount":0,
                            "serviceConversationCount":0,
                            "totalUsage":0,
                            "balance":0,
                            "revenue":0
                            }
                        }
                        """, true);
    }


    @Test
    void shouldGetAdminBalanceTenant() {
        // given
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");
        LocalDateTime localDateTime = LocalDateTime.of(2022, 1, 1, 0, 0, 0);
        Instant instant = localDateTime.toInstant(ZoneOffset.UTC);

        var tenant = tenantRepository.save(new MetaTenant().setExternalId(randomUUID()));
        preparePriceList(tenant);
        var account = accountRepository.save(
                new MetaAccount()
                        .tenant(tenant)
                        .channel(WHATSAPP)
                        .businessAccountId("ba.id")
                        .accessToken("TheAcCeSsToKen")
                        .metaAppId("123321")
                        .externalId(UUID.randomUUID())
                        .webhookVerifyToken("the_token")
                        .createdAt(instant)
                        .appId("appId")
        );
        var phoneNumber = metaPhoneNumberEntityRepository.save(
                new MetaPhoneNumber()
                        .externalId(randomUUID())
                        .source("314259242")
                        .account(account)
                        .phoneNumber("fake")
                        .name("name")
        );

        var target1 = targetWithPhoneNumber(phoneNumber, "+48111222333", 48);
        var target2 = targetWithPhoneNumber(phoneNumber, "+48222333444", 48);
        var target3 = targetWithPhoneNumber(phoneNumber, "+44333444555", 44);

        // info: message with duplicated status will not be counted twice
        var duplicatedStatusIsHandledProperly =
                delivered(outgoingText(target1, READ), "2023-10-31T11:41:55.072413Z", service("target-1-conv-1"));
        statusRepository.save(duplicatedStatusIsHandledProperly);
        statusRepository.save(duplicatedStatusIsHandledProperly);

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target1, READ), "2023-10-01T13:41:55.072413Z", service("target-1-conv-2")));

        // info: message without delivered status will not be counted
        statusRepository.save(
                sent(outgoingImage(target1, SENT), "2023-10-02T13:41:55.072413Z", service("target-1-conv-3")));

        // info: conversation started earlier will not be counted
        statusRepository.save(
                delivered(outgoingText(target2, READ), "2023-09-30T11:41:55.072413Z", service("target-2-conv-1")));
        statusRepository.save(
                delivered(outgoingImage(target2, READ), "2023-10-01T11:41:55.072413Z", service("target-2-conv-1")));

        // info: incoming message will not be counted
        statusRepository.save(
                delivered(incomingText(target2), "2023-10-01T11:41:55.072413Z", service("target-2-conv-2")));

        // info: will be counted normally
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-01T11:41:55.072413Z", service("target-3-conv-1")));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-03T11:41:55.072413Z", service("target-3-conv-2")));
        statusRepository.save(
                delivered(outgoingImage(target3, READ), "2023-10-05T11:41:55.072413Z", service("target-3-conv-3")));
        statusRepository.save(
                delivered(outgoingText(target3, READ), "2023-10-07T11:41:55.072413Z", utility("target-3-conv-4")));


        // when
        webClient
                .get()
                .uri("/api/statistics/user-balance-overview?appId={appId}&from={from}&to={to}",
                        "appId",
                        "2023-10-01",
                        "2023-10-31")
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectBody().json("""
                        {"dailyStats":
                            {
                                "2023-10-01":3,
                                "2023-10-02":0,
                                "2023-10-03":1,
                                "2023-10-04":0,
                                "2023-10-05":1,
                                "2023-10-06":0,
                                "2023-10-07":1,
                                "2023-10-08":0,
                                "2023-10-09":0,
                                "2023-10-10":0,
                                "2023-10-11":0,
                                "2023-10-12":0,
                                "2023-10-13":0,
                                "2023-10-14":0,
                                "2023-10-15":0,
                                "2023-10-16":0,
                                "2023-10-17":0,
                                "2023-10-18":0,
                                "2023-10-19":0,
                                "2023-10-20":0,
                                "2023-10-21":0,
                                "2023-10-22":0,
                                "2023-10-23":0,
                                "2023-10-24":0,
                                "2023-10-25":0,
                                "2023-10-26":0,
                                "2023-10-27":0,
                                "2023-10-28":0,
                                "2023-10-29":0,
                                "2023-10-30":0,
                                "2023-10-31":1
                            },
                            "allConversationCount":7,
                            "authenticationConversationCount":0,
                            "marketingConversationCount":0,
                            "serviceConversationCount":0,
                            "utilityConversationCount":0,
                            "totalUsage":7,
                            "balance":4003.0000,
                            "revenue":4003.0000}
                            }
                        }
                        """, true);

        this.webClient
                // when
                .get().uri(
                        "/api/{tenantId}/statistics/user-monthly-count?year=2023",
                        tenant.getExternalId().toString(), "2023-10-01", "2023-10-31"
                )
                .header("Authorization", "Bearer " + jwtToken)
                .exchange()
                // then
                .expectStatus().isOk()
                .expectHeader().contentType(APPLICATION_JSON)
                .expectBody().json("""
                        {"year":2023,"monthlyCount":{"1":0,"2":0,"3":0,"4":0,"5":0,"6":0,"7":0,"8":0,"9":1,"10":7,"11":0,"12":0}}""");
    }

    private void preparePriceList(MetaTenant tenant) {
        var priceList = new MetaPriceList();
        priceList.setTenant(tenant);
        priceList.setCountryCode(48);
        priceList.setMarketingPrice(BigDecimal.TEN);
        priceList.setServicePrice(BigDecimal.ONE);
        priceList.setUtilityPrice(BigDecimal.TEN);
        priceList.setAuthenticationPrice(BigDecimal.ONE);
        priceListRepository.save(priceList);

        var priceList2 = new MetaPriceList();
        priceList2.setTenant(tenant);
        priceList2.setCountryCode(31);
        priceList2.setMarketingPrice(BigDecimal.TEN);
        priceList2.setServicePrice(BigDecimal.ONE);
        priceList2.setUtilityPrice(BigDecimal.TEN);
        priceList2.setAuthenticationPrice(BigDecimal.ONE);
        priceListRepository.save(priceList2);

        var fees = new WhatsappPriceListMonthlyFee();
        fees.setTenant(tenant);
        fees.setFee(BigDecimal.ONE);
        fees.setDefaultMarketingPrice(BigDecimal.valueOf(1000L));
        fees.setDefaultAuthenticationPrice(BigDecimal.valueOf(1000L));
        fees.setDefaultServicePrice(BigDecimal.valueOf(1000L));
        fees.setDefaultUtilityPrice(BigDecimal.valueOf(1000L));
        priceListMonthlyFeeRepository.save(fees);
    }

    private static MetaMessageStatus sent(
            MetaMessage message, String timestamp, WhatsAppMessageConversation conversation
    ) {
        return messageStatus(message, SENT, timestamp, conversation);
    }

    private static MetaMessageStatus delivered(
            MetaMessage message, String timestamp, WhatsAppMessageConversation conversation
    ) {
        return messageStatus(message, DELIVERED, timestamp, conversation);
    }

    private static MetaMessageStatus messageStatus(
            MetaMessage message, StatusType status, String timestamp, WhatsAppMessageConversation conversation
    ) {
        return new MetaMessageStatus()
                .message(message)
                .messageStatus(status)
                .statusTimestamp(parse(timestamp))
                .conversation(conversation);
    }

    private static WhatsAppMessageConversation utility(String id) {
        return conversation(UTILITY, id);
    }

    private static WhatsAppMessageConversation service(String id) {
        return conversation(SERVICE, id);
    }

    private static WhatsAppMessageConversation conversation(ConversationCategory category, String id) {
        return new WhatsAppMessageConversation()
                .id(id)
                .category(category)
                .expirationTimestamp(Instant.now());
    }

    private MetaMessage incomingText(MetaTarget target) {
        return textMessage(target, INCOMING, READ);
    }

    private MetaMessage outgoingText(MetaTarget target, StatusType recentStatus) {
        return textMessage(target, OUTGOING, recentStatus);
    }

    private MetaMessage textMessage(MetaTarget target, MessageDirection direction, StatusType recentStatus) {
        return messageRepository.save(
                new MetaTextMessage()
                        .text("this is a text message")
                        .target(target)
                        .externalId(randomUUID())
                        .direction(direction)
                        .recentStatus(recentStatus)
        );
    }

    private MetaMessage outgoingImage(MetaTarget target, StatusType recentStatus) {
        return messageRepository.save(
                new MetaImageMessage()
                        .target(target)
                        .externalId(randomUUID())
                        .direction(OUTGOING)
                        .recentStatus(recentStatus)
        );
    }

    private MetaTarget targetWithPhoneNumber(MetaPhoneNumber phoneNumber, String destination, int countryCode) {
        return targetRepository.save(new MetaTarget()
                .externalId(randomUUID())
                .phoneNumber(phoneNumber)
                .metaDestination(
                        new MetaDestination()
                                .destination(destination)
                                .countryCode(countryCode)
                ));
    }

    @Test
    void shouldRetrieveCurrentMonthMessagingStatisticsByBusinessAccountId() {
        // given
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        var businessAccountId = "4b5c1551on";
        when(retrieveCurrentMonthMessagingStatisticsUseCase.retrieveCurrentMonthMessagingStatistics(businessAccountId))
                .thenReturn(Mono.just(new DailyMessagingStatistics(
                        Map.of(
                                1, new GroupedConversationAnalytics(11, 22, 33),
                                2, new GroupedConversationAnalytics(1, 2, 3)))));

        // when
        var response = webClient.get()
                .uri("/api/statistics/month/current?businessAccountId={businessAccountId}", businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody().json("""
                        {
                          "messagingStatistics": {
                            "1": {
                              "paidConversationCount": 11,
                              "freeConversationCount": 22,
                              "conversationCount": 33
                            },
                            "2": {
                              "paidConversationCount": 1,
                              "freeConversationCount": 2,
                              "conversationCount": 3
                            }
                          }
                        }
                        """);
    }

    @Test
    void shouldRetrieveCurrentYearMessagingStatisticsByBusinessAccountId() {
        // given
        String jwtToken = BackendTokenGenerator.createAdminTokenWithAppId("userName", "appId");

        var businessAccountId = "1nd1c4t10n5";
        when(retrieveCurrentYearMessageCountUseCase.retrieveCurrentYearMessagingStatistics(businessAccountId))
                .thenReturn(Mono.just(new MonthlyMessagingStatistics(
                        Map.of(
                                Month.JANUARY, new GroupedConversationAnalytics(11, 22, 33),
                                Month.FEBRUARY, new GroupedConversationAnalytics(1, 2, 3),
                                Month.MARCH, new GroupedConversationAnalytics(123, 0, 123),
                                Month.APRIL, new GroupedConversationAnalytics(66, 33, 99)))));

        // when
        var response = webClient.get()
                .uri("/api/statistics/year/current?businessAccountId={businessAccountId}", businessAccountId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody().json("""
                        {
                          "messagingStatistics": {
                            "JANUARY": {
                              "paidConversationCount": 11,
                              "freeConversationCount": 22,
                              "conversationCount": 33
                            },
                            "FEBRUARY": {
                              "paidConversationCount": 1,
                              "freeConversationCount": 2,
                              "conversationCount": 3
                            },
                            "MARCH": {
                              "paidConversationCount": 123,
                              "freeConversationCount": 0,
                              "conversationCount": 123
                            },
                            "APRIL": {
                              "paidConversationCount": 66,
                              "freeConversationCount": 33,
                              "conversationCount": 99
                            }
                          }
                        }
                        """);
    }

    @Test
    void shouldFailOnDateValidation_getMessagesStatisticsUserBalanceOverviewTest() {
        //given
        var tenantExternalId = UUID.fromString("c5571177-4985-4375-85a8-f9f8118b5ed5");
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 4, 1);
        String jwtToken = BackendTokenGenerator.createUserTokenWithAppId(
                "userName", "appId", String.valueOf(tenantExternalId));
        //then
        var response = webClient.get()
                .uri("/api/{tenantId}/statistics/user-daily-count?from={from}&to={to}", tenantExternalId, from, to)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        response.expectStatus().is4xxClientError()
                .expectBody()
                .jsonPath("$.message").exists()
                .jsonPath("$.status").isEqualTo("BAD_REQUEST");
    }

    @Test
    void shouldFailValidateOnNull_getMessagesStatisticsUserBalanceOverviewTest() {
        //given
        var tenantExternalId = UUID.fromString("c5571177-4985-4375-85a8-f9f8118b5ed5");
        String jwtToken = BackendTokenGenerator.createUserTokenWithAppId(
                "userName", "appId", String.valueOf(tenantExternalId));
        //then
        var response = webClient.get()
                .uri("/api/{tenantId}/statistics/user-daily-count", tenantExternalId)
                .header("Authorization", "Bearer " + jwtToken)
                .exchange();

        response.expectStatus().is4xxClientError()
                .expectBody()
                .jsonPath("$.message").exists()
                .jsonPath("$.status").isEqualTo("BAD_REQUEST");
    }

}