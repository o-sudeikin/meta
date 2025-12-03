package com.telxira.smsportal.meta.outbound.meta;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.*;
import com.telxira.smsportal.pricing.core.model.MessageCategory;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppAnalyticsClient;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.WhatsAppRestClientConfig;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.mock.mockito.MockBeans;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureWireMock(port = 0)
@TestPropertySource(properties = {
        "whatsapp.api.url=http://localhost:${wiremock.server.port}/"
})
@MockBeans({@MockBean(WhatsAppRestClientConfig.RetryConfig.class)})
@Import({MockedRabbitMqConfig.class})
class WhatsAppAnalyticsClientTest {

    @Autowired
    private WhatsAppAnalyticsClient whatsAppAnalyticsClient;

    @Test
    void shouldRetrievePricingAnalytics() {
        //given
        var businessAccountId = "273310912525563";
        var accessToken = "AcCeSsToKen";
        var query = new RetrievePricingAnalyticsQuery(
                businessAccountId, AnalyticsGranularity.MONTHLY, Instant.ofEpochMilli(1748469600), Instant.ofEpochMilli(1748552400));

        var expectedResponse = new PricingAnalytics(
                List.of(
                        new MessageAnalyticsDataPoint(
                                Instant.ofEpochSecond(1748469600),
                                Instant.ofEpochSecond(1748556000),
                                "41766013674",
                                "UA",
                                "0:MAX",
                                PricingType.REGULAR,
                                MessageCategory.AUTHENTICATION,
                                2L,
                                BigDecimal.valueOf(0.0922)
                        ),
                        new MessageAnalyticsDataPoint(
                                Instant.ofEpochSecond(1748469600),
                                Instant.ofEpochSecond(1748556000),
                                "41766013674",
                                "UA",
                                null,
                                PricingType.FREE_CUSTOMER_SERVICE,
                                MessageCategory.UTILITY,
                                1L,
                                BigDecimal.ZERO
                        ),
                        new MessageAnalyticsDataPoint(
                                Instant.ofEpochSecond(1748469600),
                                Instant.ofEpochSecond(1748556000),
                                "41766013674",
                                "UA",
                                "0:MAX",
                                PricingType.REGULAR,
                                MessageCategory.UTILITY,
                                2L,
                                BigDecimal.valueOf(0.0584)
                        ),
                        new MessageAnalyticsDataPoint(
                                Instant.ofEpochSecond(1748469600),
                                Instant.ofEpochSecond(1748556000),
                                "41766013674",
                                "UA",
                                "0:MAX",
                                PricingType.REGULAR,
                                MessageCategory.MARKETING,
                                4L,
                                BigDecimal.valueOf(0.2848)
                        )
                )
        );
        stubPricingAnalyticsHttpCall(businessAccountId, accessToken);

        //when
        final var response = whatsAppAnalyticsClient.retrievePricingAnalytics(accessToken, query);

        StepVerifier.create(response)
                .expectNextMatches(pricingAnalytics -> {
                    var actualPoints = pricingAnalytics.dataPoints();
                    var expectedPoints = expectedResponse.dataPoints();

                    // Check if lists have the same size
                    if (actualPoints.size() != expectedPoints.size()) {
                        return false;
                    }

                    // Check if all expected points exist in actual points
                    for (MessageAnalyticsDataPoint expectedPoint : expectedPoints) {
                        boolean foundMatch = actualPoints.stream()
                                .anyMatch(actualPoint ->
                                        expectedPoint.start().equals(actualPoint.start()) &&
                                                expectedPoint.end().equals(actualPoint.end()) &&
                                                expectedPoint.phoneNumber().equals(actualPoint.phoneNumber()) &&
                                                expectedPoint.country().equals(actualPoint.country()) &&
                                                Objects.equals(expectedPoint.tier(), actualPoint.tier()) && // Handle null tier
                                                expectedPoint.pricingType() == actualPoint.pricingType() &&
                                                expectedPoint.pricingCategory() == actualPoint.pricingCategory() &&
                                                expectedPoint.volume().equals(actualPoint.volume()) &&
                                                expectedPoint.cost().compareTo(actualPoint.cost()) == 0
                                );

                        if (!foundMatch) {
                            return false;
                        }
                    }
                    return true;
                })
                .expectComplete()
                .verify();


    }

    private static void stubPricingAnalyticsHttpCall(String businessAccountId, String accessToken) {
        stubFor(
                get(urlPathEqualTo("/" + businessAccountId))
                        .withQueryParam("fields", containing("pricing_analytics."))
                        .withQueryParam("access_token", equalTo(accessToken))
                        .willReturn(okJson("""
                                {
                                    "pricing_analytics": {
                                        "data": [
                                            {
                                                "data_points": [
                                                    {
                                                        "start": 1748469600,
                                                        "end": 1748556000,
                                                        "phone_number": "41766013674",
                                                        "country": "UA",
                                                        "tier": "0:MAX",
                                                        "pricing_type": "REGULAR",
                                                        "pricing_category": "AUTHENTICATION",
                                                        "volume": 2,
                                                        "cost": 0.0922
                                                    },
                                                    {
                                                        "start": 1748469600,
                                                        "end": 1748556000,
                                                        "phone_number": "41766013674",
                                                        "country": "UA",
                                                        "pricing_type": "FREE_CUSTOMER_SERVICE",
                                                        "pricing_category": "UTILITY",
                                                        "volume": 1,
                                                        "cost": 0
                                                    },
                                                    {
                                                        "start": 1748469600,
                                                        "end": 1748556000,
                                                        "phone_number": "41766013674",
                                                        "country": "UA",
                                                        "tier": "0:MAX",
                                                        "pricing_type": "REGULAR",
                                                        "pricing_category": "UTILITY",
                                                        "volume": 2,
                                                        "cost": 0.0584
                                                    },
                                                    {
                                                        "start": 1748469600,
                                                        "end": 1748556000,
                                                        "phone_number": "41766013674",
                                                        "country": "UA",
                                                        "tier": "0:MAX",
                                                        "pricing_type": "REGULAR",
                                                        "pricing_category": "MARKETING",
                                                        "volume": 4,
                                                        "cost": 0.2848
                                                    }
                                                ]
                                            }
                                        ]
                                    },
                                    "id": "355046384355370"
                                }
                                
                                """))
        );
    }

    @Test
    @Disabled
    void shouldRetrieveConversationAnalytics() {
        // given
        var businessAccountId = "273310912525563";
        var accessToken = "AcCeSsToKen";
        var query = new RetrieveConversationAnalyticsQuery(
                businessAccountId, AnalyticsGranularity.MONTHLY, Instant.ofEpochSecond(1709251200L), Instant.ofEpochSecond(1725141600L));
        stubConversationAnalyticsHttpCall(businessAccountId, accessToken);

        // when
        var response = whatsAppAnalyticsClient.retrieveConversationAnalytics(accessToken, query);

        // then
        assertThat(response).isEqualTo(new ConversationAnalytics(
                List.of(
                        new ConversationAnalyticsDataPoint(
                                Instant.ofEpochSecond(1722463200),
                                Instant.ofEpochSecond(1725141600),
                                1,
                                ConversationType.FREE_TIER,
                                "US",
                                0.0,
                                "SERVICE"),
                        new ConversationAnalyticsDataPoint(
                                Instant.ofEpochSecond(1722463200),
                                Instant.ofEpochSecond(1725141600),
                                10,
                                ConversationType.REGULAR,
                                "US",
                                0.557,
                                "AUTHENTICATION"))));
    }

    private static void stubConversationAnalyticsHttpCall(String businessAccountId, String accessToken) {
        stubFor(
                get(urlPathEqualTo("/" + businessAccountId))
                        .withQueryParam("fields", containing("conversation_analytics."))
                        .withQueryParam("access_token", equalTo(accessToken))
                        .willReturn(okJson("""
                                {
                                    "conversation_analytics": {
                                        "data": [
                                            {
                                                "data_points": [
                                                    {
                                                        "start": 1722463200,
                                                        "end": 1725141600,
                                                        "conversation": 1,
                                                        "conversation_type": "FREE_TIER",
                                                        "conversation_category": "SERVICE",
                                                        "phone_number": "15550458206",
                                                        "country": "US",
                                                        "cost": 0
                                                    },
                                                    {
                                                        "start": 1722463200,
                                                        "end": 1725141600,
                                                        "conversation": 10,
                                                        "conversation_type": "REGULAR",
                                                        "conversation_category": "AUTHENTICATION",
                                                        "phone_number": "15550458206",
                                                        "country": "US",
                                                        "cost": 0.557
                                                    }
                                                ]
                                            }
                                        ]
                                    },
                                    "id": "273310912525563"
                                }
                                """)));
    }

    @Test
    @Disabled
    void shouldRetrieveMessagingAnalytics() {
        // given
        var businessAccountId = "273310912525563";
        var accessToken = "AcCeSsToKen";
        var query = new RetrieveMessagingAnalyticsQuery(
                null, MessagingAnalyticsGranularity.DAY, Instant.ofEpochSecond(1709251200L), Instant.ofEpochSecond(1725141600L));
        stubMessagingAnalyticsHttpCall(businessAccountId, accessToken);

        // when
        var response = whatsAppAnalyticsClient.retrieveMessagingAnalytics(businessAccountId, accessToken, query);

        // then
        assertThat(response).isEqualTo(new MessagingAnalytics(
                List.of("16505550111", "16505550113"),
                List.of("US", "BR"),
                MessagingAnalyticsGranularity.DAY,
                List.of(
                        new MessagingAnalyticsDataPoint(
                                Instant.ofEpochSecond(1543543200), Instant.ofEpochSecond(1543629600), 196093, 179715),
                        new MessagingAnalyticsDataPoint(
                                Instant.ofEpochSecond(1543802400), Instant.ofEpochSecond(1543888800), 132465, 124392))));
    }

    private static void stubMessagingAnalyticsHttpCall(String businessAccountId, String accessToken) {
        stubFor(
                get(urlPathEqualTo("/" + businessAccountId))
                        .withQueryParam("fields", containing("analytics."))
                        .withQueryParam("access_token", equalTo(accessToken))
                        .willReturn(okJson("""
                                {
                                  "analytics": {
                                    "phone_numbers": [
                                      "16505550111",
                                      "16505550113"
                                    ],
                                    "country_codes": [
                                      "US",
                                      "BR"
                                    ],
                                    "granularity": "DAY",
                                    "data_points": [
                                      {
                                        "start": 1543543200,
                                        "end": 1543629600,
                                        "sent": 196093,
                                        "delivered": 179715
                                      },
                                      {
                                        "start": 1543802400,
                                        "end": 1543888800,
                                        "sent": 132465,
                                        "delivered": 124392
                                      }
                                    ]
                                  },
                                  "id": "102290129340398"
                                }
                                """)));
    }

    @Test
    @Disabled
    void shouldThrowExceptionWhenRetrievingMessagingAnalyticsFails() {
        // given
        var businessAccountId = "273310912525563";
        var accessToken = "AcCeSsToKen";
        var query = new RetrieveMessagingAnalyticsQuery(
                null, MessagingAnalyticsGranularity.DAY, Instant.ofEpochSecond(1709251200L), Instant.ofEpochSecond(1725141600L));
        stubMessagingAnalyticsFailingHttpCall(businessAccountId, accessToken);

        // when
        assertThatThrownBy(() -> whatsAppAnalyticsClient.retrieveMessagingAnalytics(businessAccountId, accessToken, query))
                .isInstanceOf(MetaAnalyticsException.class);
    }

    private static void stubMessagingAnalyticsFailingHttpCall(String businessAccountId, String accessToken) {
        stubFor(
                get(urlPathEqualTo("/" + businessAccountId))
                        .withQueryParam("fields", containing("analytics."))
                        .withQueryParam("access_token", equalTo(accessToken))
                        .willReturn(badRequest()));
    }
}
