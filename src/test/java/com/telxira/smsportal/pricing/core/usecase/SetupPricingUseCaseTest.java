package com.telxira.smsportal.pricing.core.usecase;


import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.DictionaryDialCodesEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaAccountEntityRepository;
import com.telxira.smsportal.meta.outbound.persistence.MetaTenantEntityRepository;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingListDto;
import com.telxira.smsportal.pricing.adapter.outbound.PricingTierRangeJpaRepository;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureWebTestClient
@AutoConfigureTestDatabase(replace = NONE)
@Import({MockedRabbitMqConfig.class})
@DirtiesContext
class SetupPricingUseCaseTest {

    @Autowired
    private SetupPricingUseCase setupPricingUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private WebTestClient webClient;

    @Autowired
    private PricingRepository pricingRepository;

    @Autowired
    private MetaAccountEntityRepository metaAccountRepository;

    @Autowired
    private MetaTenantEntityRepository metaTenantRepository;

    @Autowired
    private PricingTierRangeJpaRepository tierRangeRepository;

    @Autowired
    private DictionaryDialCodesEntityRepository dialCodeRepository;

    @AfterEach
    void tearDown() {
        pricingRepository.deleteAll();
        metaAccountRepository.deleteAll();
        metaTenantRepository.deleteAll();
        tierRangeRepository.deleteAll();
    }

    @BeforeEach
    void init() {
        MetaTenant metaTenant = new MetaTenant().setExternalId(UUID.randomUUID());
        metaTenantRepository.save(metaTenant);
        metaAccountRepository.save(MetaAccount.builder()
                .tenant(metaTenant)
                .businessAccountId("1234")
                .channel(WHATSAPP)
                .accessToken("TheAcCeSsToKen")
                .externalId(metaTenant.getExternalId())
                .metaAppId("123321")
                .webhookVerifyToken("the_token")
                .appId("appId")
                .build());
        dialCodeRepository.saveAll(List.of(
                new DictionaryDialCode("48", "Poland", "PL"),
                new DictionaryDialCode("34", "Spain", "ES")
        ));
        LocalDate from = LocalDate.of(2020, 1, 1);
        LocalDate to = null;
        tierRangeRepository.saveAll(
                List.of(
                        //Poland
                        new PricingTierRange(null, "Tier 1", new Country(48), 0L, 100L, false,
                                PricingTierCategory.AUTHENTICATION, PricingTierRange.TierType.LIST,
                                new TiersSchedule(from, to)),
                        //Spain
                        new PricingTierRange(null, "Tier 2", new Country(34), 101L, null, true,
                                PricingTierCategory.AUTHENTICATION, PricingTierRange.TierType.TIER,
                                new TiersSchedule(from, to)),
                        //Poland
                        new PricingTierRange(null, "Tier 3", new Country(48), 200L, 2000L, false,
                                PricingTierCategory.UTILITY, PricingTierRange.TierType.TIER,
                                new TiersSchedule(from, to))
                )
        );
    }

    @Test
    @WithMockUser(roles = "USER")
    void userShouldNotHaveAccessToSettingPricing() {
        // given
        var businessAccountId = "1234";

        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                          "countries": [
                            {
                              "callingCode": 34
                            }
                          ],
                          "price": {
                            "marketingPrice": 0.1,
                            "utilityPrice": 0.1,
                            "authenticationPrice": 0.1,
                            "authInternationalPrice": 0.1,
                            "servicePrice": 0.1
                          },
                          "schedule": {
                            "startDate": "2200-11-11T11:11:11",
                            "endDate": "2221-12-12T12:12:12"
                          }
                        }
                        """)
                .exchange();

        // then
        response.expectStatus().isForbidden();
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldSetupPrice() {
        // given
        var businessAccountId = "1234";
        // when
        String body = """
                {
                  "countries": [
                    {"callingCode" : 34}
                  ],
                  "price": {
                    "marketingPrice": 0.1,
                    "utilityPrice": 0.2,
                    "authenticationPrice": 0.3,
                    "authInternationalPrice": 0.4,
                    "servicePrice": 0.4
                  },
                  "tiers": {
                    "AUTHENTICATION": [
                        {
                            "name": "Tier 1",
                            "price": 0.0025
                        },
                        {
                            "name": "Tier 2",
                            "price": 0.002
                        }
                    ]
                               },
                  "schedule": {
                    "startDate": "2200-11-11T11:11:11",
                    "endDate": "2221-12-12T12:12:12"
                  }
                }
                """;
        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue(body)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").exists()
                .jsonPath("$[0].id").isNumber()
                .jsonPath("$[0].country.callingCode").isEqualTo(34)
                .jsonPath("$[0].marketingPrice").isEqualTo(0.1)
                .jsonPath("$[0].utilityPrice").isEqualTo(0.2)
                .jsonPath("$[0].authenticationPrice").isEqualTo(0.3)
                .jsonPath("$[0].authInternationalPrice").isEqualTo(0.0)
                .jsonPath("$[0].servicePrice").isEqualTo(0.4)
                .jsonPath("$[0].startDate").isEqualTo("2200-11-11")
                .jsonPath("$[0].endDate").isEqualTo("2221-12-12")
                .jsonPath("$[0].tiers").isMap()
                .jsonPath("$[0].tiers.AUTHENTICATION").isArray()
                .jsonPath("$[0].tiers.AUTHENTICATION.size()").isEqualTo(1);

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldSetupPricelIfCountryIsEligible() {
        // given
        var businessAccountId = "1234";
        // when
        String body = """
                {
                  "countries": [
                    {"callingCode" : 20}
                  ],
                  "price": {
                    "marketingPrice": 0.1,
                    "utilityPrice": 0.2,
                    "authenticationPrice": 0.3,
                    "authInternationalPrice": 0.4,
                    "servicePrice": 0.4
                  },
                  "schedule": {
                    "startDate": "2200-11-11T11:11:11",
                    "endDate": "2221-12-12T12:12:12"
                  }
                }
                """;
        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue(body)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].authInternationalPrice").isEqualTo(0.4);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldNotSetupPriceIfCountryIsNotEligible() {
        // given
        var businessAccountId = "1234";
        // when
        String body = """
                {
                  "countries": [
                    {"callingCode" : 34}
                  ],
                  "price": {
                    "marketingPrice": 0.1,
                    "utilityPrice": 0.2,
                    "authenticationPrice": 0.3,
                    "authInternationalPrice": 0.4,
                    "servicePrice": 0.4
                  },
                  "tiers": {
                    "AUTHENTICATION": [
                        {
                            "name": "Tier 1",
                            "price": 0.0025
                        },
                        {
                            "name": "Tier 2",
                            "price": 0.002
                        }
                    ]
                               },
                  "schedule": {
                    "startDate": "2200-11-11T11:11:11",
                    "endDate": "2221-12-12T12:12:12"
                  }
                }
                """;
        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue(body)
                .exchange();

        // then

        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].authInternationalPrice").isEqualTo(0.0);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldSetupTwoPrices() {
        // given
        var businessAccountId = "1234";

        // when
        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                          "countries": [
                            {"callingCode" : 34},
                            {"callingCode" : 48}
                          ],
                          "price": {
                            "marketingPrice": 0.11,
                            "utilityPrice": 0.21,
                            "authenticationPrice": 0.31,
                            "authInternationalPrice": 0.31,
                            "servicePrice": 0.41
                          },
                          "schedule": {
                            "startDate": "2200-11-11T11:11:11",
                            "endDate": "2221-12-12T12:12:12"
                          }
                        }
                        """)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").exists()
                .jsonPath("$[0].id").isNumber()
                .jsonPath("$[1].id").exists()
                .jsonPath("$[1].id").isNumber()
                .jsonPath("$[0].country.callingCode").isEqualTo(34)
                .jsonPath("$[1].country.callingCode").isEqualTo(48)
                .jsonPath("$[0].marketingPrice").isEqualTo(0.11)
                .jsonPath("$[0].utilityPrice").isEqualTo(0.21)
                .jsonPath("$[0].authenticationPrice").isEqualTo(0.31)
                .jsonPath("$[0].servicePrice").isEqualTo(0.41)
                .jsonPath("$[0].startDate").isEqualTo("2200-11-11")
                .jsonPath("$[0].endDate").isEqualTo("2221-12-12")
                .jsonPath("$[1].marketingPrice").isEqualTo(0.11)
                .jsonPath("$[1].utilityPrice").isEqualTo(0.21)
                .jsonPath("$[1].servicePrice").isEqualTo(0.41)
                .jsonPath("$[1].startDate").isEqualTo("2200-11-11")
                .jsonPath("$[1].endDate").isEqualTo("2221-12-12");

    }

    @Test
    @Transactional
    void shouldSetupPricing() {
        // given
        var cmd = new SetupPricingCommand(
                "1234",
                List.of(new Country(34)),
                new MessageCategoryDefaultPrice(
                        new BigDecimal("0.1"),
                        new BigDecimal("0.2"),
                        new BigDecimal("0.3"),
                        new BigDecimal("0.4"),
                        new BigDecimal("0.5")),
                Collections.emptyMap(),
                new PricingSchedule(LocalDate.of(2050, 12, 12), LocalDate.of(2051, 12, 22)));

        // when
        Mono<List<PricingListDto>> listMono = setupPricingUseCase.setupPricing(cmd);

        // then
        listMono.subscribe(id -> assertThat(entityManager.find(Pricing.class, id))
                .usingRecursiveComparison()
                .ignoringFields("createdAt", "updatedAt")
                .isEqualTo(
                        Pricing.builder()
                                .country(new Country(34))
                                .businessAccountId("businessAccountId")
                                .price(
                                        new MessageCategoryDefaultPrice(
                                                new BigDecimal("0.1"),
                                                new BigDecimal("0.2"),
                                                new BigDecimal("0.3"),
                                                new BigDecimal("0.4"),
                                                new BigDecimal("0.5")))
                                .schedule(new PricingSchedule(LocalDate.of(2050, 12, 12), LocalDate.of(2051, 12, 22)))
                                .build()));
    }

    @Test
    @Transactional
    void shouldFailToSetupPricingWhenConflictingPricingPresent() {
        // given
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(34))
                        .businessAccountId("1234")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.5")))
                        .schedule(new PricingSchedule(LocalDate.of(2050, 12, 10), LocalDate.of(2051, 12, 12)))
                        .build());

        // and
        var cmd = new SetupPricingCommand(
                "1234",
                List.of(new Country(34)),
                new MessageCategoryDefaultPrice(
                        new BigDecimal(1),
                        new BigDecimal(2),
                        new BigDecimal(3),
                        new BigDecimal(4),
                        new BigDecimal(5)),
                Collections.emptyMap(),
                new PricingSchedule(LocalDate.of(2050, 12, 12), LocalDate.of(2051, 12, 22)));

        // when
        Mono<List<PricingListDto>> result = setupPricingUseCase.setupPricing(cmd);

        //then
        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof PricingAlreadyScheduledForGivenPeriodException)
                .verify();

    }

    @ParameterizedTest
    @MethodSource("pricingsWithInvalidValues")
    @Transactional
    void shouldFailToSetupPricingWhenValuesInvalid(SetupPricingCommand cmd) {
        // when-then
        assertThatThrownBy(() -> setupPricingUseCase.setupPricing(cmd).subscribe())
                .isInstanceOf(Exception.class);
    }

    private static Stream<Arguments> pricingsWithInvalidValues() {
        return Stream.of(
                //Price cannot be negative
                Arguments.of(
                        new SetupPricingCommand(
                                "1234",
                                List.of(new Country(34)),
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("-1"),
                                        new BigDecimal("2"),
                                        new BigDecimal("3"),
                                        new BigDecimal("4"),
                                        new BigDecimal("5")),
                                Collections.emptyMap(),
                                new PricingSchedule(LocalDate.of(2150, 12, 12), LocalDate.of(2151, 12, 22)))),
                //Start date should be in the future
                Arguments.of(
                        new SetupPricingCommand(
                                "businessAccountId",
                                List.of(new Country(34)),
                                new MessageCategoryDefaultPrice(
                                        BigDecimal.ONE,
                                        BigDecimal.ONE,
                                        BigDecimal.ONE,
                                        BigDecimal.ONE,
                                        BigDecimal.ONE),
                                Collections.emptyMap(),
                                new PricingSchedule(LocalDate.now(), LocalDate.of(2134, 12, 22)))),
                //Start and end date cannot be in the past
                Arguments.of(
                        new SetupPricingCommand(
                                "businessAccountId",
                                List.of(new Country(34)),
                                new MessageCategoryDefaultPrice(
                                        BigDecimal.ONE,
                                        BigDecimal.ONE,
                                        BigDecimal.ONE,
                                        BigDecimal.ONE,
                                        BigDecimal.ONE),
                                Collections.emptyMap(),
                                new PricingSchedule(LocalDate.of(1999, 12, 12), LocalDate.of(1999, 12, 22)))));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldSetupPriceWithoutEndDateIfPriceAlreadyExistsForPreviousPeriod() {
        // given
        var businessAccountId = "1234";
        Pricing existingPrice = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2021, 1, 1), LocalDate.of(2022, 1, 1)))
                .businessAccountId(businessAccountId)
                .country(new Country(34))
                .build();
        pricingRepository.save(existingPrice);


        // when
        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue("""
                        {
                          "countries": [
                            {"callingCode" : 34}
                          ],
                          "price": {
                            "marketingPrice": 0.1,
                            "utilityPrice": 0.2,
                            "authenticationPrice": 0.3,
                            "authInternationalPrice": 0.4,
                            "servicePrice": 0.5
                          },
                          "schedule": {
                            "startDate": "2200-11-11T11:11:11"
                          }
                        }
                        """)
                .exchange();

        // then
        response.expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").exists()
                .jsonPath("$[0].id").isNumber()
                .jsonPath("$[0].country.callingCode").isEqualTo(34)
                .jsonPath("$[0].marketingPrice").isEqualTo(0.1)
                .jsonPath("$[0].utilityPrice").isEqualTo(0.2)
                .jsonPath("$[0].authenticationPrice").isEqualTo(0.3)
                .jsonPath("$[0].servicePrice").isEqualTo(0.5)
                .jsonPath("$[0].startDate").isEqualTo("2200-11-11");

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldNotSetupPriceWithoutEndDateIfPriceEndDateIsTheSameAsStartDateOfPersistedPrice() {
        // given
        var businessAccountId = "1234";
        Pricing existingPrice = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2021, 1, 1), LocalDate.now().plusDays(1)))
                .businessAccountId(businessAccountId)
                .country(new Country(34))
                .build();
        pricingRepository.save(existingPrice);


        // when
        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue(String.format("""
                        {
                          "countries": [
                            {"callingCode" : 34}
                          ],
                          "price": {
                            "marketingPrice": 0.1,
                            "utilityPrice": 0.2,
                            "authenticationPrice": 0.3,
                            "authInternationalPrice": 0.4,
                            "servicePrice": 0.5
                          },
                          "schedule": {
                            "validFrom": "%s"
                          }
                        }
                        """, LocalDate.now().plusDays(1)))
                .exchange();

        // then
        response.expectStatus().is5xxServerError();

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldNotSetupPriceWithoutEndDateIfPriceWithoutEndDateExist() {
        // given
        var businessAccountId = "1234";
        Pricing existingPrice = Pricing.builder()
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2021, 1, 1), null))
                .businessAccountId(businessAccountId)
                .country(new Country(34))
                .build();
        pricingRepository.save(existingPrice);


        // when
        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue(String.format("""
                        {
                          "countries": [
                            {"callingCode" : 34}
                          ],
                          "price": {
                            "marketingPrice": 0.1,
                            "utilityPrice": 0.2,
                            "authenticationPrice": 0.3,
                            "authInternationalPrice": 0.4,
                            "servicePrice": 0.5
                          },
                          "schedule": {
                            "validFrom": "%s"
                          }
                        }
                        """, LocalDate.now().plusDays(1)))
                .exchange();

        // then
        response.expectStatus().is5xxServerError();

    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldNotSetupPriceWithoutNotExistingCallingCode() {
        // given
        var businessAccountId = "1234";
        int notExistCallingCode = 123;
        // when
        var response = webClient.post()
                .uri("/api/pricing/{businessAccountId}/price", businessAccountId)
                .contentType(APPLICATION_JSON)
                .bodyValue(String.format("""
                        {
                          "countries": [
                            {"callingCode" : %s}
                          ],
                          "price": {
                            "marketingPrice": 0.1,
                            "utilityPrice": 0.2,
                            "authenticationPrice": 0.3,
                            "authInternationalPrice": 0.4,
                            "servicePrice": 0.5
                          },
                          "schedule": {
                            "startDate": "%s"
                          }
                        }
                        """, notExistCallingCode, LocalDate.now().plusDays(1)))
                .exchange();

        List<Pricing> pricingEmpty =
                pricingRepository.findByCountryAndBusinessAccountId(new Country(notExistCallingCode), businessAccountId);

        response.expectStatus().isOk();
        assertEquals(0, pricingEmpty.size());
    }

}
