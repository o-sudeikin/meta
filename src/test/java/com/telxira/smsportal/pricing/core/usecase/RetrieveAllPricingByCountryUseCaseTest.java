package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.meta.MockedRabbitMqConfig;
import com.telxira.smsportal.pricing.adapter.inbound.rest.expose.PricingListDto;
import com.telxira.smsportal.pricing.core.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace.NONE;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureTestDatabase(replace = NONE)
@Import(MockedRabbitMqConfig.class)
class RetrieveAllPricingByCountryUseCaseTest {

    @Autowired
    private RetrieveAllPricingByCountryUseCase retrieveAllPricingByCountryUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    @Transactional
    void shouldRetrieveAllPricingByCountryIncludingBlocked() {
        // given
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(34))
                        .businessAccountId("businessAccountId")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.1")))
                        .schedule(new PricingSchedule(LocalDate.of(2011, 11, 11), LocalDate.of(2012, 12, 12)))
                        .build());
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(34))
                        .businessAccountId("businessAccountId")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.2")))
                        .schedule(new PricingSchedule(LocalDate.of(2012, 12, 10), LocalDate.of(2022, 12, 12)))
                        .build());
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(34))
                        .businessAccountId("businessAccountId")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.3")))
                        .schedule(new PricingSchedule(LocalDate.of(2023, 11, 23), LocalDate.of(2024, 12, 24)))
                        .build());
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(33))
                        .businessAccountId("businessAccountId")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.4")))
                        .schedule(new PricingSchedule(LocalDate.of(2012, 12, 10), LocalDate.of(2022, 12, 12)))
                        .build());

        // and
        var query = new RetrieveAllPricingByCountryQuery(new Country(34), "businessAccountId");

        // when
        var results = retrieveAllPricingByCountryUseCase.retrieveAllPricingByCountry(query);

        // then
        assertThat(results)
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .ignoringFields("id", "createdAt", "updatedAt")
                .isEqualTo(List.of(
                        PricingListDto.builder()
                                .country(new Country(34))
                                .marketingPrice(new BigDecimal("0.1"))
                                .servicePrice(new BigDecimal("0.1"))
                                .utilityPrice(new BigDecimal("0.1"))
                                .authenticationPrice(new BigDecimal("0.1"))
                                .authInternationalPrice(new BigDecimal("0.1"))
                                .startDate(LocalDateTime.of(2011, 11, 11, 11, 11, 11).toLocalDate())
                                .endDate(LocalDateTime.of(2012, 12, 12, 12, 12, 12).toLocalDate())
                                .tiers(Collections.emptyMap())
                                .build(),
                        PricingListDto.builder()
                                .country(new Country(34))
                                .marketingPrice(new BigDecimal("0.2"))
                                .servicePrice(new BigDecimal("0.2"))
                                .utilityPrice(new BigDecimal("0.2"))
                                .authenticationPrice(new BigDecimal("0.2"))
                                .authInternationalPrice(new BigDecimal("0.2"))
                                .startDate(LocalDateTime.of(2012, 12, 10, 10, 10, 10).toLocalDate())
                                .endDate(LocalDateTime.of(2022, 12, 12, 22, 22, 22).toLocalDate())
                                .tiers(Collections.emptyMap())
                                .build(),
                        PricingListDto.builder()
                                .country(new Country(34))
                                .marketingPrice(new BigDecimal("0.3"))
                                .servicePrice(new BigDecimal("0.3"))
                                .utilityPrice(new BigDecimal("0.3"))
                                .authenticationPrice(new BigDecimal("0.3"))
                                .authInternationalPrice(new BigDecimal("0.3"))
                                .startDate(LocalDateTime.of(2023, 11, 23, 23, 23, 23).toLocalDate())
                                .endDate(LocalDateTime.of(2024, 12, 24, 0, 24, 24).toLocalDate())
                                .tiers(Collections.emptyMap())
                                .build()));
    }

    @Test
    @Transactional
    void shouldRetrieveAllPricingByCountry() {
        // given
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(34))
                        .businessAccountId("businessAccountId")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.1"),
                                        new BigDecimal("0.1")))
                        .schedule(new PricingSchedule(LocalDate.of(2011, 11, 11), LocalDate.of(2012, 12, 12)))
                        .build());
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(34))
                        .businessAccountId("businessAccountId")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.2"),
                                        new BigDecimal("0.2")))
                        .schedule(new PricingSchedule(LocalDate.of(2021, 11, 21), LocalDate.of(2022, 12, 22)))
                        .build());
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(34))
                        .businessAccountId("businessAccountId")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.3"),
                                        new BigDecimal("0.3")))
                        .schedule(new PricingSchedule(LocalDate.of(2023, 12, 23), LocalDate.of(2023, 12, 23)))
                        .build());
        entityManager.merge(
                Pricing.builder()
                        .country(new Country(33))
                        .businessAccountId("businessAccountId")
                        .price(
                                new MessageCategoryDefaultPrice(
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.4"),
                                        new BigDecimal("0.4")))
                        .schedule(new PricingSchedule(LocalDate.of(2012, 12, 10), LocalDate.of(2022, 12, 12)))
                        .build());

        // and
        var query = new RetrieveAllPricingByCountryQuery(new Country(34), "businessAccountId");

        // when
        var results = retrieveAllPricingByCountryUseCase.retrieveAllPricingByCountry(query);

        // then
        assertThat(results)
                .usingRecursiveComparison()
                .ignoringFields("id", "createdAt", "updatedAt")
                .ignoringCollectionOrder()
                .isEqualTo(List.of(
                        PricingListDto.builder()
                                .country(new Country(34))
                                .marketingPrice(new BigDecimal("0.1"))
                                .servicePrice(new BigDecimal("0.1"))
                                .utilityPrice(new BigDecimal("0.1"))
                                .authenticationPrice(new BigDecimal("0.1"))
                                .authInternationalPrice(new BigDecimal("0.1"))
                                .startDate(LocalDateTime.of(2011, 11, 11, 11, 11, 11).toLocalDate())
                                .endDate(LocalDateTime.of(2012, 12, 12, 12, 12, 12).toLocalDate())
                                .tiers(Collections.emptyMap())
                                .build(),
                        PricingListDto.builder()
                                .country(new Country(34))
                                .marketingPrice(new BigDecimal("0.2"))
                                .servicePrice(new BigDecimal("0.2"))
                                .utilityPrice(new BigDecimal("0.2"))
                                .authenticationPrice(new BigDecimal("0.2"))
                                .authInternationalPrice(new BigDecimal("0.2"))
                                .startDate(LocalDateTime.of(2021, 11, 21, 21, 21, 21).toLocalDate())
                                .endDate(LocalDateTime.of(2022, 12, 22, 22, 22, 22).toLocalDate())
                                .tiers(Collections.emptyMap())
                                .build(),
                        PricingListDto.builder()
                                .country(new Country(34))
                                .marketingPrice(new BigDecimal("0.3"))
                                .servicePrice(new BigDecimal("0.3"))
                                .utilityPrice(new BigDecimal("0.3"))
                                .authenticationPrice(new BigDecimal("0.3"))
                                .authInternationalPrice(new BigDecimal("0.3"))
                                .startDate(LocalDateTime.of(2023, 12, 23, 21, 21, 21).toLocalDate())
                                .endDate(LocalDateTime.of(2023, 12, 23, 22, 22, 22).toLocalDate())
                                .tiers(Collections.emptyMap())
                                .build()));
    }
}