package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.meta.core.model.DictionaryDialCode;
import com.telxira.smsportal.meta.core.model.MetaAccount;
import com.telxira.smsportal.meta.core.model.MetaTenant;
import com.telxira.smsportal.meta.outbound.persistence.*;
import com.telxira.smsportal.pricing.adapter.outbound.PricingTierRangeJpaRepository;
import com.telxira.smsportal.pricing.core.model.*;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static com.telxira.smsportal.meta.core.model.ChannelType.WHATSAPP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@Slf4j
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
@Sql(value = "/scripts/ModifyPricingUseCaseTest.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(value = "/scripts/ModifyPricingUseCaseTestAfter.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class ModifyPricingUseCaseTest {

    @Autowired
    private ModifyPricingUseCase updatePricingUseCase;

    @Autowired
    private PricingRepository pricingRepository;

    @Autowired
    private MetaAccountEntityRepository metaAccountRepository;

    @Autowired
    private MetaTenantEntityRepository metaTenantRepository;

    @Autowired
    private DictionaryDialCodesEntityRepository dialCodesRepository;

    @Autowired
    private PricingTierRangeJpaRepository tierRangeRepository;

//    @AfterEach
//    void tearDown() {
//        pricingRepository.deleteAll();
//        tierRangeRepository.deleteAll();
//        metaAccountRepository.deleteAll();
//        metaTenantRepository.deleteAll();
//    }

//    @BeforeEach
//    void init() {
//        MetaTenant metaTenant = new MetaTenant().setExternalId(UUID.randomUUID());
//        metaTenantRepository.save(metaTenant);
//        metaAccountRepository.save(MetaAccount.builder()
//                .tenant(metaTenant)
//                .businessAccountId("businessAccountId")
//                .channel(WHATSAPP)
//                .accessToken("TheAcCeSsToKen")
//                .externalId(metaTenant.getExternalId())
//                .metaAppId("123321")
//                .webhookVerifyToken("the_token")
//                .appId("appId")
//                .build());
//    }

    @Test
    @Order(1)
    @Transactional
    void shouldUpdateScheduledFuturePrice() {
        Pricing pricing = Pricing.builder()
                .country(new Country(33))
                .businessAccountId("businessAccountId")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2210, 10, 10), LocalDate.of(2222, 12, 22)))
                .build();
        Pricing saved = pricingRepository.save(pricing);

        var cmd = new UpdatePricingCommand(
                saved.getId(),
                new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN),
                new PricingSchedule(LocalDate.of(2210, 11, 11), LocalDate.of(2222, 12, 22)),
                Collections.emptyMap(),
                "lorem ipsum");

        List<Pricing> pricingByCountry = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(pricingByCountry).hasSize(1);
        assertThat(pricingByCountry.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
        assertThat(pricingByCountry.get(0).getSchedule()).isEqualTo(new PricingSchedule(LocalDate.of(2210, 10, 10), LocalDate.of(2222, 12, 22)));

        // when
        updatePricingUseCase.modifyPricing("businessAccountId", cmd).subscribe();

        // then
        List<Pricing> updatedPricing = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(updatedPricing).hasSize(1);
        assertThat(updatedPricing.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN));
        assertThat(updatedPricing.get(0).getSchedule()).isEqualTo(new PricingSchedule(LocalDate.of(2210, 11, 11), LocalDate.of(2222, 12, 22)));
    }

    @Test
    @Order(2)
    void shouldUpdateVolumeTier() {
        Pricing pricing = createPricingWithVolumeTiers();
        Pricing saved = pricingRepository.save(pricing);

        Map<PricingTierCategory, List<PricingTierEntry>> tierMap = Map.of(
                PricingTierCategory.AUTHENTICATION, List.of(
                        new PricingTierEntry("Tier 1", BigDecimal.valueOf(10)),
                        new PricingTierEntry("Tier 2", BigDecimal.valueOf(20))
                ),
                PricingTierCategory.UTILITY, List.of(
                        new PricingTierEntry("Tier 1", BigDecimal.valueOf(30)),
                        new PricingTierEntry("Tier 2", BigDecimal.valueOf(40))));

        var cmd = new UpdatePricingCommand(
                saved.getId(),
                new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN),
                new PricingSchedule(LocalDate.of(2210, 11, 11), LocalDate.of(2222, 12, 22)),
                tierMap,
                "lorem ipsum");

        // when
        Mono<Void> result = updatePricingUseCase.modifyPricing("businessAccountId", cmd);

        // then
        StepVerifier.create(result)
                .expectComplete().verify();

        Optional<Pricing> pricingFromDb = pricingRepository.findById(saved.getId());

        if (pricingFromDb.isPresent()) {
            assertThat(pricingFromDb.get().getPricingTiers()).hasSize(4);

            pricingFromDb.get().getPricingTiers()
                    .stream()
                    .filter(pricingTier -> {
                        PricingTierRange pricingTierRange = pricingTier.getRanges().stream()
                                .filter(ptr -> ptr.getCategory().equals(PricingTierCategory.AUTHENTICATION))
                                .findFirst().orElseThrow(IllegalArgumentException::new);
                        return pricingTierRange
                                .getCategory().equals(PricingTierCategory.AUTHENTICATION);
                    })
                    .findFirst()
                    .ifPresent(updatedTier -> assertTrue(updatedTier.getPrice().compareTo(BigDecimal.valueOf(10)) == 0
                            || updatedTier.getPrice().compareTo(BigDecimal.valueOf(20)) == 0));
        }
    }

    @Test
    @Order(3)
    void testNotUpdatePricingTierIfNoRequest() {
        Pricing pricing = createPricingWithVolumeTiers();
        Pricing saved = pricingRepository.save(pricing);

        var cmd = new UpdatePricingCommand(
                saved.getId(),
                new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN),
                new PricingSchedule(LocalDate.of(2210, 11, 11), LocalDate.of(2222, 12, 22)),
                Collections.emptyMap(),
                "lorem ipsum");

        // when
        Mono<Void> result = updatePricingUseCase.modifyPricing("businessAccountId", cmd);

        // then
        StepVerifier.create(result)
                .expectComplete().verify();

        Optional<Pricing> pricingFromDb = pricingRepository.findById(saved.getId());

        if (pricingFromDb.isPresent()) {
            assertThat(pricingFromDb.get().getPricingTiers()).hasSize(4);

            pricingFromDb.get().getPricingTiers()
                    .stream()
                    .filter(pricingTier -> {
                        PricingTierRange pricingTierRange = pricingTier.getRanges().stream()
                                .filter(ptr -> ptr.getCategory().equals(PricingTierCategory.AUTHENTICATION))
                                .findFirst().orElseThrow(IllegalArgumentException::new);
                        return PricingTierCategory.AUTHENTICATION.equals(pricingTierRange.getCategory());
                    })
                    .findFirst()
                    .ifPresent(updatedTier -> assertTrue(updatedTier.getPrice().compareTo(BigDecimal.valueOf(0)) == 0
                            || updatedTier.getPrice().compareTo(BigDecimal.valueOf(1)) == 0));
        }
    }

    @Test
    @Order(4)
    @Transactional
    void shouldUpdateFuturePriceWithoutEndDate() {
        Pricing pricing = Pricing.builder()
                .country(new Country(33))
                .businessAccountId("businessAccountId")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2210, 10, 10), null))
                .build();
        Pricing saved = pricingRepository.save(pricing);

        var cmd = new UpdatePricingCommand(
                saved.getId(),
                new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN),
                new PricingSchedule(LocalDate.of(2210, 11, 11), null),
                Collections.emptyMap(),
                "lorem ipsum");

        List<Pricing> pricingByCountry = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(pricingByCountry).hasSize(1);
        assertThat(pricingByCountry.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
        assertThat(pricingByCountry.get(0).getSchedule()).isEqualTo(new PricingSchedule(LocalDate.of(2210, 10, 10), null));

        // when
        updatePricingUseCase.modifyPricing("businessAccountId", cmd).subscribe();

        // then
        List<Pricing> updatedPricing = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(updatedPricing).hasSize(1);
        assertThat(updatedPricing.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN));
        assertThat(updatedPricing.get(0).getSchedule()).isEqualTo(new PricingSchedule(LocalDate.of(2210, 11, 11), null));
    }

    @Test
    @Order(5)
    @Transactional
    void shouldNotAllowToUpdatePastPrices() {
        Pricing pricing = Pricing.builder()
                .country(new Country(33))
                .businessAccountId("businessAccountId")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2023, 10, 10), LocalDate.of(2024, 12, 22)))
                .build();
        Pricing saved = pricingRepository.save(pricing);

        var cmd = new UpdatePricingCommand(
                saved.getId(),
                new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN),
                new PricingSchedule(LocalDate.of(2210, 11, 11), LocalDate.of(2222, 12, 22)),
                Collections.emptyMap(),
                "lorem ipsum");

        // when
        Mono<Void> result = updatePricingUseCase.modifyPricing("businessAccountId", cmd);

        // then
        StepVerifier.create(result)
                .expectError(UnmodifiablePriceException.class)
                .verify();

        List<Pricing> updatedPricing = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(updatedPricing).hasSize(1);
        assertThat(updatedPricing.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
    }

    @Test
    @Order(6)
    @Transactional
    void shouldNotAllowToUpdateActivePrices() {
        Pricing pricing = Pricing.builder()
                .country(new Country(33))
                .businessAccountId("businessAccountId")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2023, 10, 10), LocalDate.of(2222, 12, 22)))
                .build();
        Pricing saved = pricingRepository.save(pricing);

        var cmd = new UpdatePricingCommand(
                saved.getId(),
                new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN),
                new PricingSchedule(LocalDate.of(2210, 11, 11), LocalDate.of(2222, 12, 22)),
                Collections.emptyMap(),
                "lorem ipsum");

        // when
        Mono<Void> updatedVoid = updatePricingUseCase.modifyPricing("businessAccountId", cmd);

        // then
        StepVerifier.create(updatedVoid)
                .expectError(UnmodifiablePriceException.class)
                .verify();

        List<Pricing> updatedPricing = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(updatedPricing).hasSize(1);
        assertThat(updatedPricing.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
    }

    @Test
    @Order(7)
    @Transactional
    void shouldUpdatePriceFromFutureWithoutEndDate() {
        //given
        PricingSchedule before = new PricingSchedule(LocalDate.now().plusDays(1), null);
        PricingSchedule after = new PricingSchedule(LocalDate.now().plusDays(1), LocalDate.of(2210, 12, 1));


        Pricing pricing = Pricing.builder()
                .country(new Country(33))
                .businessAccountId("businessAccountId")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(before)
                .build();
        Pricing saved = pricingRepository.save(pricing);

        List<Pricing> pricingByCountry = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(pricingByCountry).hasSize(1);

        var cmd = new UpdatePricingCommand(
                saved.getId(),
                new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN),
                after,
                Collections.emptyMap(),
                "lorem ipsum");

        // when
        updatePricingUseCase.modifyPricing("businessAccountId", cmd).subscribe();

        // then
        List<Pricing> updatedPricing = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(updatedPricing).hasSize(1);
        assertThat(updatedPricing.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN));
        assertThat(updatedPricing.get(0).getSchedule()).isEqualTo(after);
        assertThat(updatedPricing.get(0).getUpdateReason()).isEqualTo("lorem ipsum");
    }

    @Test
    @Order(8)
    @Transactional
    void shouldNotAllowPriceActiveWithoutEndDate() {
        Pricing pricing = Pricing.builder()
                .country(new Country(33))
                .businessAccountId("businessAccountId")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2024, 12, 10), null))
                .build();
        Pricing saved = pricingRepository.save(pricing);

        var cmd = new UpdatePricingCommand(
                saved.getId(),
                new MessageCategoryDefaultPrice(BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.TEN),
                new PricingSchedule(LocalDate.of(2222, 12, 10), null),
                Collections.emptyMap(),
                "lorem ipsum");

        List<Pricing> pricingByCountry = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(pricingByCountry).hasSize(1);
        assertThat(pricingByCountry.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
        assertThat(pricingByCountry.get(0).getSchedule()).isEqualTo(new PricingSchedule(LocalDate.of(2024, 12, 10), null));

        // when
        Mono<Void> updateVoid = updatePricingUseCase.modifyPricing("businessAccountId", cmd);

        // then
        StepVerifier.create(updateVoid)
                .expectError(UnmodifiablePriceException.class)
                .verify();

        List<Pricing> updatedPricing = pricingRepository.findByCountryAndBusinessAccountId(new Country(33), "businessAccountId");
        assertThat(updatedPricing).hasSize(1);
        assertThat(updatedPricing.get(0).getPrice()).isEqualTo(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE));
        assertThat(updatedPricing.get(0).getSchedule()).isEqualTo(new PricingSchedule(LocalDate.of(2024, 12, 10), null));
    }

    private Pricing createPricingWithVolumeTiers() {
        Pricing pricing = Pricing.builder()
                .country(new Country(48))
                .businessAccountId("businessAccountId")
                .price(new MessageCategoryDefaultPrice(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE))
                .schedule(new PricingSchedule(LocalDate.of(2210, 10, 10), LocalDate.of(2222, 12, 22)))
                .build();

        List<PricingTier> tiers = createTiers(pricing);
        pricing.setPricingTiers(tiers);
        return pricing;
    }

    private List<PricingTier> createTiers(Pricing pricing) {
        DictionaryDialCode dialCode = new DictionaryDialCode("48", "Poland", "PL");
        dialCodesRepository.save(dialCode);
        Country country = new Country(48);
        LocalDate from = LocalDate.of(2023, 1, 1);
        LocalDate to = LocalDate.of(2030, 12, 31);

        PricingTierRange auth1 = tierRangeRepository.save(
                new PricingTierRange(null, "Tier 1", country, 0L, 100L, false, PricingTierCategory.AUTHENTICATION, PricingTierRange.TierType.LIST,
                        new TiersSchedule(from, to)));
        PricingTierRange auth2 = tierRangeRepository.save(
                new PricingTierRange(null, "Tier 2", country, 101L, 200L, false, PricingTierCategory.AUTHENTICATION, PricingTierRange.TierType.TIER,
                        new TiersSchedule(from, to)));

        PricingTierRange utility1 = tierRangeRepository.save(
                new PricingTierRange(null, "Tier 1", country, 0L, 100L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.LIST,
                        new TiersSchedule(from, to)));
        PricingTierRange utility2 = tierRangeRepository.save(
                new PricingTierRange(null, "Tier 2", country, 101L, 200L, false, PricingTierCategory.UTILITY, PricingTierRange.TierType.TIER,
                        new TiersSchedule(from, to)));

        return List.of(
                new PricingTier(null, pricing, List.of(auth1), BigDecimal.ZERO, Instant.now()),
                new PricingTier(null, pricing, List.of(auth2), BigDecimal.valueOf(1), Instant.now()),
                new PricingTier(null, pricing, List.of(utility1), BigDecimal.ZERO, Instant.now()),
                new PricingTier(null, pricing, List.of(utility2), BigDecimal.valueOf(1), Instant.now()));
    }

}
