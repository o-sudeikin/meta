package com.telxira.smsportal.pricing.core.usecase;

import com.telxira.smsportal.pricing.core.model.Country;
import com.telxira.smsportal.pricing.core.model.Pricing;
import com.telxira.smsportal.pricing.core.model.MessageCategoryDefaultPrice;
import com.telxira.smsportal.pricing.core.model.PricingSchedule;
import com.telxira.smsportal.pricing.core.model.RetrieveAllPricingByCountryQuery;
import com.telxira.smsportal.pricing.core.port.outbound.PricingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PricingScheduleConflictDetectionServiceTest {

    private final PricingRepository pricingRepository = mock(PricingRepository.class);
    private final PricingScheduleConflictDetectionService pricingScheduleConflictDetectionService =
            new PricingScheduleConflictDetectionService(pricingRepository);

    @Test
    void shouldDetectConflictWhenPricingScheduleIsFullyOverlapping() {
        // given
        var country = new Country(34);
        var businessAccountId = "businessAccountId";

        // and
        when(pricingRepository.findAll(new RetrieveAllPricingByCountryQuery(country, businessAccountId)))
                .thenReturn(List.of(
                        Pricing.builder()
                                .country(country)
                                .businessAccountId(businessAccountId)
                                .price(
                                        new MessageCategoryDefaultPrice(
                                                new BigDecimal("0.1"),
                                                new BigDecimal("0.2"),
                                                new BigDecimal("0.3"),
                                                new BigDecimal("0.4"),
                                                new BigDecimal("0.5")))
                                .schedule(new PricingSchedule(
                                        LocalDate.of(2012, 1, 1), LocalDate.of(2012, 12, 12)))
                                .build()));
        var pricing = Pricing.builder()
                .country(country)
                .businessAccountId(businessAccountId)
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2012, 11, 11), LocalDate.of(2012, 12, 12)))
                .build();

        // when
        boolean isConflicting = pricingScheduleConflictDetectionService.isPricingScheduleConflicting(pricing);

        // then
        assertThat(isConflicting).isTrue();
    }

    @ParameterizedTest
    @MethodSource("partiallyOverlappingPricingSchedules")
    void shouldDetectConflictWhenPricingScheduleIsPartiallyOverlapping(
            PricingSchedule existingPricingSchedule, PricingSchedule newPricingSchedule) {
        // given
        var country = new Country(34);
        var businessAccountId = "businessAccountId";

        // and
        when(pricingRepository.findAll(new RetrieveAllPricingByCountryQuery(country, businessAccountId)))
                .thenReturn(List.of(
                        Pricing.builder()
                                .country(country)
                                .businessAccountId(businessAccountId)
                                .price(
                                        new MessageCategoryDefaultPrice(
                                                new BigDecimal("0.1"),
                                                new BigDecimal("0.2"),
                                                new BigDecimal("0.3"),
                                                new BigDecimal("0.4"),
                                                new BigDecimal("0.5")))
                                .schedule(existingPricingSchedule)
                                .build()));
        var pricing = Pricing.builder()
                .country(country)
                .businessAccountId(businessAccountId)
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(newPricingSchedule)
                .build();

        // when
        boolean isConflicting = pricingScheduleConflictDetectionService.isPricingScheduleConflicting(pricing);

        // then
        assertThat(isConflicting).isTrue();
    }

    private static Stream<Arguments> partiallyOverlappingPricingSchedules() {
        return Stream.of(
                Arguments.of(
                        new PricingSchedule(
                                LocalDate.of(2012, 1, 1), LocalDate.of(2012, 10, 26)),
                        new PricingSchedule(
                                LocalDate.of(2012, 10, 12), LocalDate.of(2012, 12, 12))),
                Arguments.of(
                        new PricingSchedule(
                                LocalDate.of(2012, 10, 12), LocalDate.of(2012, 12, 12)),
                        new PricingSchedule(
                                LocalDate.of(2012, 1, 1), LocalDate.of(2012, 10, 26))),
                Arguments.of(
                        new PricingSchedule(
                                LocalDate.of(2012, 10, 10), LocalDate.of(2012, 12, 12)),
                        new PricingSchedule(
                                LocalDate.of(2012, 11, 11), LocalDate.of(2012, 11, 22))),
                Arguments.of(
                        new PricingSchedule(
                                LocalDate.of(2012, 11, 11), LocalDate.of(2012, 11, 22)),
                        new PricingSchedule(
                                LocalDate.of(2012, 10, 10), LocalDate.of(2012, 12, 12))),
                Arguments.of(
                        new PricingSchedule(
                                LocalDate.of(2012, 11, 11), LocalDate.of(2012, 11, 22)),
                        new PricingSchedule(
                                LocalDate.of(2012, 10, 10), LocalDate.of(2012, 11, 11))),
                Arguments.of(
                        new PricingSchedule(
                                LocalDate.of(2012, 11, 11), LocalDate.of(2012, 11, 22)),
                        new PricingSchedule(
                                LocalDate.of(2012, 11, 22), LocalDate.of(2012, 12, 12))));
    }

    @Test
    void shouldDetectConflictWhenPricingScheduleIsIdentical() {
        // given
        var country = new Country(34);
        var businessAccountId = "businessAccountId";
        var pricingSchedule = new PricingSchedule(
                LocalDate.of(2011, 11, 11), LocalDate.of(2012, 12, 12));

        // and
        when(pricingRepository.findAll(new RetrieveAllPricingByCountryQuery(country, businessAccountId)))
                .thenReturn(List.of(
                        Pricing.builder()
                                .country(country)
                                .businessAccountId(businessAccountId)
                                .price(
                                        new MessageCategoryDefaultPrice(
                                                new BigDecimal("0.1"),
                                                new BigDecimal("0.2"),
                                                new BigDecimal("0.3"),
                                                new BigDecimal("0.4"),
                                                new BigDecimal("0.5")))
                                .schedule(pricingSchedule)
                                .build()));
        var pricing = Pricing.builder()
                .country(country)
                .businessAccountId(businessAccountId)
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(pricingSchedule)
                .build();

        // when
        boolean isConflicting = pricingScheduleConflictDetectionService.isPricingScheduleConflicting(pricing);

        // then
        assertThat(isConflicting).isTrue();
    }

    @Test
    void shouldNotDetectConflictWhenPricingScheduleIsNotOverlapping() {
        // given
        var country = new Country(34);
        var businessAccountId = "businessAccountId";

        // and
        when(pricingRepository.findAll(new RetrieveAllPricingByCountryQuery(country, businessAccountId)))
                .thenReturn(List.of(
                        Pricing.builder()
                                .country(country)
                                .businessAccountId(businessAccountId)
                                .price(
                                        new MessageCategoryDefaultPrice(
                                                new BigDecimal("0.1"),
                                                new BigDecimal("0.2"),
                                                new BigDecimal("0.3"),
                                                new BigDecimal("0.4"),
                                                new BigDecimal("0.5")))
                                .schedule(new PricingSchedule(
                                        LocalDate.of(2001, 1, 1), LocalDate.of(2006, 6, 6)))
                                .build()));
        var pricing = Pricing.builder()
                .country(country)
                .businessAccountId(businessAccountId)
                .price(
                        new MessageCategoryDefaultPrice(
                                new BigDecimal("0.1"),
                                new BigDecimal("0.2"),
                                new BigDecimal("0.3"),
                                new BigDecimal("0.4"),
                                new BigDecimal("0.5")))
                .schedule(new PricingSchedule(
                        LocalDate.of(2010, 10, 10), LocalDate.of(2012, 12, 12)))
                .build();

        // when
        boolean isConflicting = pricingScheduleConflictDetectionService.isPricingScheduleConflicting(pricing);

        // then
        assertThat(isConflicting).isFalse();
    }
}